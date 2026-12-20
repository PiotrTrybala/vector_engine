package pl.piotrtrybala.database.engine.executor.async;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.Executor;
import pl.piotrtrybala.database.engine.executor.async.handlers.*;
import pl.piotrtrybala.database.executor.async.handlers.*;
import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.enums.ExecutorError;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AsyncExecutor implements Executor<AsyncResult, Payload> {

    private static final Logger LOGGER = LogManager.getLogger(AsyncExecutor.class.getName());

    private final Map<CommandType, CommandHandler> handlers;

    public AsyncExecutor() {
        this.handlers = new HashMap<>();
        this.handlers.put(CommandType.HANDSHAKE, new HandshakeCommandHandler());
        this.handlers.put(CommandType.AUTH, new AuthCommandHandler());
        this.handlers.put(CommandType.QUERY, new QueryCommandHandler());
        this.handlers.put(CommandType.SHOW, new ShowCommandHandler());
        this.handlers.put(CommandType.USE_COLLECTION, new UseCommandHandler());
        this.handlers.put(CommandType.CREATE_COLLECTION, new CreateCommandHandler());
        this.handlers.put(CommandType.INSERT, new InsertCommandHandler());
        this.handlers.put(CommandType.PASSWORD, new PasswordCommandHandler());
        this.handlers.put(CommandType.UPDATE, new UpdateCommandHandler());
        this.handlers.put(CommandType.SELECT, new SelectCommandHandler());
    }

    @Override
    public AsyncResult execute(Payload payload) {
        LOGGER.info("dispatching {}", payload.getCommand().getCommandType().toString());
        CommandHandler handler = this.handlers.get(payload.getCommand().getCommandType());
        if (handler == null) {
            return new Error(ExecutorError.UNSUPPORTED_COMMAND_TYPE);
        }
        List<Middleware<Context>> middlewares = handler.getMiddleware();
        LOGGER.info("processing middlewares: {} found", middlewares.size());
        for (Middleware<Context> middleware : middlewares) {
            if (!middleware.allow(payload.getContext())) {
                return middleware.reason()::toCharArray;
            }
        }
        AsyncResult result = handler.handle(payload.getContext(), payload.getCommand());
        handler.after(payload.getContext());
        return result;
    }
}
