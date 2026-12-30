package pl.piotrtrybala.database.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.Entrypoint;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandParser;
import pl.piotrtrybala.database.command.Parser;
import pl.piotrtrybala.database.engine.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.engine.executor.WAL;
import pl.piotrtrybala.database.engine.executor.database.Executor;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.Payload;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLInfoStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.InfoStore;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DatabaseEngine implements Engine {

    private static final Logger LOGGER = LogManager.getLogger(DatabaseEngine.class.getName());

    private final EntrypointConfig.EngineConfig config;
    private ExecutorService workerPool;
    private Parser<Command> parser;
    private pl.piotrtrybala.database.engine.executor.Executor<Result, Payload> executor;
    private final WAL wal;
    private final InfoStore infoStore;

    public DatabaseEngine(EntrypointConfig.EngineConfig config, WAL wal, InfoStore store) {
        this.config = config;
        this.wal = wal;
        this.infoStore = store;
    }

    @Override
    public void init() throws EngineException {
        this.workerPool = Executors.newFixedThreadPool(
                config.getWorkers()
        );
        this.parser = new CommandParser();
        this.executor = new Executor(this.infoStore);

        if (Entrypoint.getInstance().getConfig().getEngineConfig().getJournalMode() == EntrypointConfig.JournalMode.WAL) {
            LOGGER.info("recovering from WAL...");
            try {
                long sequence = infoStore.getSequence();
                LOGGER.info("last sequence: {}", sequence);
                this.wal.recover(infoStore.getSequence(), entry -> {
                    this.executor.execute(new Payload(null, entry.command(), entry.sequence()));
                });
            } catch(IOException e) {
                LOGGER.error("failed to recover WAL: {}", e.getMessage());
                throw new RuntimeException(e);
            } catch (RepositoryException e) {
                LOGGER.error("failed to retrieve sequence: {}", e.getMessage());
                throw new RuntimeException(e);
            }
        }
    }

    public boolean isWALInitialized() {
        return this.wal != null;
    }

    @Override
    public void run() throws EngineException {

        try (Selector selector = Selector.open();
             ServerSocketChannel serverChannel = ServerSocketChannel.open()
        ) {

            serverChannel.bind(new InetSocketAddress(config.getPort()));
            serverChannel.configureBlocking(false);
            serverChannel.setOption(StandardSocketOptions.SO_REUSEADDR, true);
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);

            while (true) {
                selector.select();

                Set<SelectionKey> selectionKeys = selector.selectedKeys();
                Iterator<SelectionKey> iterator = selectionKeys.iterator();

                while (iterator.hasNext()) {
                    SelectionKey key = iterator.next();
                    iterator.remove();

                    if (!key.isValid()) {
                        continue;
                    }

                    if (key.isAcceptable()) {
                        accept(selector, serverChannel);
                    } else if (key.isReadable()) {
                        key.interestOps(key.interestOps() & ~SelectionKey.OP_READ);
                        read(selector, key);
                    }
                }
            }

        } catch (IOException e) {
            LOGGER.error("engine io error: {}", e.getMessage());
        } finally {
            workerPool.shutdown();
        }
    }

    private void accept(Selector selector, ServerSocketChannel serverChannel) throws IOException {
        SocketChannel socketChannel = serverChannel.accept();
        socketChannel.configureBlocking(false);

        EngineContext context = new EngineContext(socketChannel);
        socketChannel.register(selector, SelectionKey.OP_READ, context);
        LOGGER.info("accepted new connection from {}", socketChannel.getRemoteAddress());
    }

    private void read(Selector selector, SelectionKey key) {
        EngineContext context = (EngineContext) key.attachment();
        context.attachKey(key);

        SocketChannel channel = context.getChannel();
        if (channel == null) {
            return;
        }

        ByteBuffer buffer = ByteBuffer.allocate(config.getMaxCommandBufferSize());
        try {
            int bytesRead = channel.read(buffer);
            if (bytesRead == -1) {
                closeClient(context);
                return;
            }
            buffer.flip();

            List<Command> commands;
            try {
                char[] source = StandardCharsets.UTF_8.decode(buffer).toString().toCharArray();
                commands = parser.parse(source);
            } catch (CommandException e) {
                LOGGER.error("failed to parse commands: {}", e.getMessage());

                ErrorResult result = new ErrorResult(Source.PARSER, Status.NOT_PARSED, Error.FAILED_TO_PARSE);
                result.setData(new HashMap<>(Map.of(
                        "message", e.getMessage()
                )));
                enableRead(key);
                context.write(EmbeddingUtils.toBytes(result.getResult()));
                context.flush();
                buffer.clear();
                return;
            }


            List<Command> finalCommands = commands;
            workerPool.submit(() -> {
                try {
                    for (Command command : finalCommands) {

                        Result result = null;
                        if (command.isMutating() && Entrypoint.getInstance().getConfig().getEngineConfig().getJournalMode() == EntrypointConfig.JournalMode.WAL) {
                            // append into WAL
                            try {
                                long seq = wal.append(command);
                                result = this.executor.execute(new Payload(context, command, seq));
                                wal.checkpoint(seq);
                            } catch (IOException e) {
                                LOGGER.error("failed to log into wal: {}", e.getMessage());
                            }
                        } else {
                            result = this.executor.execute(new Payload(context, command));
                        }

                        BaseResult baseResult = (BaseResult) result;

                        if ((baseResult.getSource() == Source.HANDSHAKE && baseResult.isHandshakeError())
                                || (baseResult.getSource() == Source.QUERY && baseResult.isQueryError())) {
                            char[] output = result.getResult();
                            context.write(EmbeddingUtils.toBytes(output));
                            context.flush();
                            return;
                        }

                        char[] output = result.getResult();
                        context.write(EmbeddingUtils.toBytes(output));
                        context.flush();
                    }
                } catch (IOException e) {
                    LOGGER.error("failed to write data to client: {}", e.getMessage());
                } catch (Exception e) {
                    LOGGER.error("failed to execute command: {}", e.getMessage());
                    try {
                        context.write(EmbeddingUtils.toBytes(e.getMessage().toCharArray()));
                        context.flush();
                    } catch (IOException ex) {
                        LOGGER.error("could not write data to client: {}", e.getMessage());
                    }
                } finally {
                    try {
                        if (key.isValid()) {
                            this.enableRead(key);
                            key.selector().wakeup();
                        }
                    } catch (Exception ignored) {
                    }
                }
            });

            buffer.clear();
        } catch (IOException e) {
            LOGGER.warn("connection error with client: {}", e.getMessage());
            this.closeClient(context);
        }
    }

    private void enableRead(SelectionKey key) {
        try {
            synchronized (key) {
                if (key.isValid()) {
                    key.interestOps(key.interestOps() | SelectionKey.OP_READ);
                    key.selector().wakeup();
                }
            }
        } catch (CancelledKeyException ignored) {
        }
    }

    private void closeClient(EngineContext context) {
        try {
            LOGGER.info("closing client connection");
            context.close();
        } catch (Exception e) {
            LOGGER.error("failed to close client: {}", e.getMessage());
        }
    }
}
