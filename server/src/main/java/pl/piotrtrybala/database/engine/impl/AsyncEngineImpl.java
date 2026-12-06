package pl.piotrtrybala.database.engine.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandParser;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.impl.CommandParserImpl;
import pl.piotrtrybala.database.embeddings.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.Engine;
import pl.piotrtrybala.database.engine.EngineException;
import pl.piotrtrybala.database.executor.Executor;
import pl.piotrtrybala.database.executor.async.AsyncExecutor;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.Payload;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AsyncEngineImpl implements Engine {

    private static final Logger LOGGER = LogManager.getLogger(AsyncEngineImpl.class.getName());


    private final EntrypointConfig.EngineConfig config;
    private ExecutorService workerPool;
    private CommandParser parser;
    private Executor<AsyncResult, pl.piotrtrybala.database.executor.async.Payload> executor;

    public AsyncEngineImpl(EntrypointConfig.EngineConfig config) {
        this.config = config;
    }

    @Override
    public void init() throws EngineException {
        this.workerPool = Executors.newFixedThreadPool(
                config.processingWorkerPoolSize()
        );
        this.parser = new CommandParserImpl();
        this.executor = new AsyncExecutor();
    }

    @Override
    public void run() throws EngineException {

        try (Selector selector = Selector.open();
             ServerSocketChannel serverChannel = ServerSocketChannel.open()
        ) {

            serverChannel.bind(new InetSocketAddress(config.port()));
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

        ByteBuffer buffer = ByteBuffer.allocate(config.maxQueryBufferSize());

        try {
            int bytesRead = channel.read(buffer);
            if (bytesRead == -1) {
                closeClient(context);
                return;
            }
            buffer.flip();
            try {
                List<Command> commands = parser.parse(StandardCharsets.UTF_8.decode(buffer).array());
                workerPool.submit(() -> {
                    try {
                        for (Command command : commands) {
                            AsyncResult result = this.executor.execute(new Payload(context, command));
                            BaseResult baseResult = (BaseResult) result;

                            if ((baseResult.getSource() == Source.HANDSHAKE && baseResult.isHandshakeError())
                                    || (baseResult.getSource() == Source.QUERY && baseResult.isQueryError())) {
                                char[] output = result.getResult();
                                context.write(EmbeddingUtils.toBytes(output));
                                context.flush();
                                break;
                            }

                            char[] output = result.getResult();
                            context.write(EmbeddingUtils.toBytes(output));
                            context.flush();
                        }
                    } catch (IOException e) {
                        LOGGER.error("could not write data to client: {}", e.getMessage());
                    } catch (Exception e) {
                        LOGGER.error("failed to execute command: " + e.getMessage());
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
                            LOGGER.error("exception: {}", ignored.getMessage());
                        }
                    }
                });
            } catch (CommandException e) {
                LOGGER.error("failed to parse commands: {}", e.getMessage());
                context.write(EmbeddingUtils.toBytes(e.getMessage().toCharArray()));
                context.flush();
            } catch (Exception e) {
                LOGGER.error("failed to execute commands: {}", e.getMessage());
                context.write(EmbeddingUtils.toBytes(e.getMessage().toCharArray()));
                context.flush();
            }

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
