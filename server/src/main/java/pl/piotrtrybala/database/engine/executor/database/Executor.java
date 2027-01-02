package pl.piotrtrybala.database.engine.executor.database;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.handlers.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.enums.ExecutorError;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLInfoStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.InfoStore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Executor implements pl.piotrtrybala.database.engine.executor.Executor<Result, Payload> {

    private static final Logger LOGGER = LogManager.getLogger(Executor.class.getName());

    private final InfoStore infoStore;
    private final Map<CommandType, CommandHandler> handlers;

    public Executor(InfoStore store) {
        this.infoStore = store;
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
        this.handlers.put(CommandType.DELETE, new DeleteCommandHandler());
    }

    @Override
    public Result execute(Payload payload) {

        if (payload.getSequence() != -1) { // wal is used
            try {
                long sequence = payload.getSequence();
                infoStore.updateSequence(sequence);
            } catch (RepositoryException e) {
                LOGGER.error("failed to update wal sequence: {}", e.getMessage());
                return new Error(ExecutorError.WAL);
            }
        }

        LOGGER.info("dispatching {}", payload.getCommand().getCommandType().toString());
        CommandHandler handler = this.handlers.get(payload.getCommand().getCommandType());
        if (handler == null) {
            return new Error(ExecutorError.UNSUPPORTED_COMMAND_TYPE);
        }
        List<Middleware<EngineContext>> middlewares = handler.getMiddleware();
        LOGGER.info("processing middlewares: {} found", middlewares.size());
        for (Middleware<EngineContext> middleware : middlewares) {
            if (!middleware.allow(payload.getContext())) {
                return middleware.reason()::toCharArray;
            }
        }
        Result result = handler.handle(payload.getContext(), payload.getCommand());
        handler.after(payload.getContext());
        return result;
    }
}
