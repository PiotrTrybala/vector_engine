package pl.piotrtrybala.database.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.Entrypoint;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandParser;
import pl.piotrtrybala.database.command.CommandParserImpl;
import pl.piotrtrybala.database.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.executor.Executor;
import pl.piotrtrybala.database.executor.async.AsyncExecutor;
import pl.piotrtrybala.database.executor.async.results.base.*;
import pl.piotrtrybala.database.executor.async.Payload;
import pl.piotrtrybala.database.executor.async.results.base.Error;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AsyncEngine implements pl.piotrtrybala.database.engine.Engine {

    private static final Logger LOGGER = LogManager.getLogger(AsyncEngine.class.getName());

    private final EntrypointConfig.EngineConfig config;
    private ExecutorService workerPool;
    private CommandParser parser;
    private Executor<AsyncResult, pl.piotrtrybala.database.executor.async.Payload> executor;

    public AsyncEngine(EntrypointConfig.EngineConfig config) {
        this.config = config;
    }

    @Override
    public void init() throws EngineException {
        this.workerPool = Executors.newFixedThreadPool(
                config.getWorkers()
        );
        this.parser = new CommandParserImpl();
        this.executor = new AsyncExecutor();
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

    @Override
    public void replay(long seq, byte[] bytes) {

        Command command = Command.deserialize(bytes);

    }

    private void accept(Selector selector, ServerSocketChannel serverChannel) throws IOException {
        SocketChannel socketChannel = serverChannel.accept();
        socketChannel.configureBlocking(false);

        Context context = new Context(socketChannel);
        socketChannel.register(selector, SelectionKey.OP_READ, context);
        LOGGER.info("accepted new connection from {}", socketChannel.getRemoteAddress());
    }

    private void read(Selector selector, SelectionKey key) {
        Context context = (Context) key.attachment();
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

            List<Command> commands = new ArrayList<>();
            try {
                char[] source = StandardCharsets.UTF_8.decode(buffer).array();
                commands = parser.parse(source);
            } catch (CommandException e) {
                LOGGER.error("failed to parse commands: {}", e.getMessage());

                ErrorResult result = new ErrorResult(Source.PARSER, Status.NOT_PARSED, Error.FAILED_TO_PARSE);
                result.setData(new HashMap<>(Map.of(
                        "message", e.getMessage()
                )));
                context.write(EmbeddingUtils.toBytes(result.getResult()));
                context.flush();
                buffer.clear();
                return;
            }


            List<Command> finalCommands = commands;
            workerPool.submit(() -> {
                try {
                    for (Command command : finalCommands) {
                        if (command.isMutating()) {
                            Entrypoint.getInstance().getWal().append(command.serialize()).join();
                        }
                        AsyncResult result = this.executor.execute(new Payload(context, command));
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

    private void closeClient(Context context) {
        try {
            LOGGER.info("closing client connection");
            context.close();
        } catch (Exception e) {
            LOGGER.error("failed to close client: {}", e.getMessage());
        }
    }
}
