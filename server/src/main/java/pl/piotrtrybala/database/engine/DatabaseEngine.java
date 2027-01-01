package pl.piotrtrybala.database.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandParser;
import pl.piotrtrybala.database.command.Parser;
import pl.piotrtrybala.database.engine.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.engine.executor.database.Executor;
import pl.piotrtrybala.database.engine.executor.database.Payload;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.InfoStore;
import pl.piotrtrybala.database.engine.wal.WalManager;
import tlschannel.NeedsReadException;
import tlschannel.NeedsWriteException;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseEngine implements Engine {

    private static final Logger LOGGER = LogManager.getLogger(DatabaseEngine.class.getName());

    private final EntrypointConfig.EngineConfig engineConfig;
    private final EntrypointConfig.TLSConfig tlsConfig;
    private final InfoStore infoStore;

    private ExecutorService workerPool;
    private Parser<Command> parser;
    private pl.piotrtrybala.database.engine.executor.Executor<Result, Payload> executor;
    private SSLContext sslContext;
    private Selector selector;

    private final Queue<Runnable> selectorTasks = new ConcurrentLinkedQueue<>();

    private final Object walLock = new Object();
    private boolean walFailed;

    public DatabaseEngine(EntrypointConfig.EngineConfig engineConfig, EntrypointConfig.TLSConfig tlsConfig,
                          InfoStore infoStore) {
        this.engineConfig = engineConfig;
        this.tlsConfig = tlsConfig;
        this.infoStore = infoStore;
    }

    @Override
    public void init() throws EngineException {
        workerPool = Executors.newFixedThreadPool(engineConfig.getWorkers());
        parser = new CommandParser();
        executor = new Executor(infoStore);

        try {
            if (tlsConfig.enableTls()) {
                sslContext = ContextFactory.authenticatedContext(tlsConfig.getTlsVersion().toString());
            }
            if (isWalEnabled()) recover();
        } catch (GeneralSecurityException | RepositoryException | IOException e) {
            throw new RuntimeException("failed to initialize engine", e);
        }
    }

    private boolean isWalEnabled() {
        return engineConfig.getJournalMode() == EntrypointConfig.JournalMode.WAL;
    }

    private void recover() throws RepositoryException, IOException {
        WalManager.getInstance().wal().recover(infoStore.getSequence(), entry -> {
            Command command = Command.deserialize(entry.payload());
            executor.execute(new Payload(EngineContext.forRecovery(), command, entry.sequence()));
        });
    }

    @Override
    public void run() throws EngineException {
        try (Selector openSelector = Selector.open();
             ServerSocketChannel serverChannel = ServerSocketChannel.open()) {

            selector = openSelector;
            serverChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
            serverChannel.bind(new InetSocketAddress(engineConfig.getPort()));
            serverChannel.configureBlocking(false);
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (!Thread.currentThread().isInterrupted()) {
                selector.select();

                Runnable task;
                while ((task = selectorTasks.poll()) != null) task.run();

                Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
                while (iterator.hasNext()) {
                    SelectionKey key = iterator.next();
                    iterator.remove();
                    if (!key.isValid()) continue;

                    if (key.isAcceptable()) {
                        accept(serverChannel);
                    } else {
                        service((EngineContext) key.attachment());
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedEngineFailure(e);
        } finally {
            workerPool.shutdown();
        }
    }

    private static final class UncheckedEngineFailure extends RuntimeException {
        UncheckedEngineFailure(IOException cause) {
            super("engine io error", cause);
        }
    }

    private void accept(ServerSocketChannel serverChannel) {
        SocketChannel socket = null;
        try {
            socket = serverChannel.accept();
            if (socket == null) return;
            socket.configureBlocking(false);

            EngineContext context = new EngineContext(tlsConfig.enableTls(), sslContext, socket);
            SelectionKey key = socket.register(selector, SelectionKey.OP_READ, context);
            context.attach(key, () -> {
                selectorTasks.add(() -> service(context));
                selector.wakeup();
            });
            LOGGER.info("accepted new connection from {}", socket.getRemoteAddress());
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("failed to accept connection: {}", e.getMessage());
            try {
                if (socket != null) socket.close();
            } catch (IOException ignored) {
                // nothing more to do
            }
        }
    }

    /**
     * Moves a connection forward: sends queued data, then reads the next request.
     * Runs on the selector thread only, so TLS and interestOps need no locking.
     */
    private void service(EngineContext context) {
        SelectionKey key = context.key();
        if (!key.isValid()) return;
        try {
            if (!context.drain()) {
                key.interestOps(SelectionKey.OP_WRITE);
            } else if (context.isCloseRequested()) {
                context.closeNow();
            } else if (context.isBusy()) {
                key.interestOps(0);  // no new request until this one is done
            } else {
                read(context, key);
            }
        } catch (NeedsReadException e) {
            key.interestOps(SelectionKey.OP_READ);
        } catch (NeedsWriteException e) {
            key.interestOps(SelectionKey.OP_WRITE);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("closing client: {}", e.getMessage());
            context.closeNow();  // one bad client must not stop the server
        }
    }

    private void read(EngineContext context, SelectionKey key) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(engineConfig.getMaxCommandBufferSize());
        int interest = SelectionKey.OP_READ;
        try {
            // Read until nothing is left: TLS may hold data the selector cannot see.
            while (buffer.hasRemaining()) {
                int n = context.getChannel().read(buffer);
                if (n < 0) {
                    context.closeNow();
                    return;
                }
                if (n == 0) break;
            }
        } catch (NeedsReadException e) {
            // everything available has been read
        } catch (NeedsWriteException e) {
            interest = SelectionKey.OP_WRITE;
        }

        if (buffer.position() == 0) {
            key.interestOps(interest);
            return;
        }
        if (!buffer.hasRemaining()) {
            LOGGER.warn("request too large, closing client");
            context.closeNow();
            return;
        }

        buffer.flip();
        char[] source = StandardCharsets.UTF_8.decode(buffer).toString().toCharArray();
        context.setBusy(true);
        key.interestOps(0);
        workerPool.execute(() -> process(context, source));
    }

    /** Runs on a worker thread. */
    private void process(EngineContext context, char[] source) {
        try {
            for (Command command : parser.parse(source)) {
                Result result = execute(context, command);
                context.write(EmbeddingUtils.toBytes(result.getResult()));
                context.flush();

                BaseResult base = (BaseResult) result;
                if ((base.getSource() == Source.HANDSHAKE && base.isHandshakeError())
                        || (base.getSource() == Source.QUERY && base.isQueryError())) {
                    break;
                }
            }
        } catch (CommandException e) {
            LOGGER.warn("failed to parse commands: {}", e.getMessage());
            ErrorResult result = new ErrorResult(Source.PARSER, Status.NOT_PARSED, Error.FAILED_TO_PARSE);
            result.setData(new HashMap<>(Map.of("message", String.valueOf(e.getMessage()))));
            send(context, result.getResult());
        } catch (Exception e) {
            LOGGER.error("failed to execute command", e);
            send(context, "internal error".toCharArray());
        } finally {
            context.setBusy(false);
            selectorTasks.add(() -> service(context));  // send the rest, read again
            selector.wakeup();
        }
    }

    private Result execute(EngineContext context, Command command) throws IOException {
        if (!command.isMutating() || !isWalEnabled()) {
            return executor.execute(new Payload(context, command));
        }
        synchronized (walLock) {
            if (walFailed) throw new IOException("writes are disabled until restart");
            long sequence = WalManager.getInstance().wal().append(command.serialize());
            try {
                return executor.execute(new Payload(context, command, sequence));
            } catch (RuntimeException e) {
                walFailed = true;  // logged but maybe not applied: recovery must replay it
                throw e;
            }
        }
    }

    private void send(EngineContext context, char[] message) {
        try {
            context.write(EmbeddingUtils.toBytes(message));
            context.flush();
        } catch (IOException e) {
            LOGGER.warn("could not write to client: {}", e.getMessage());
        }
    }
}