package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.CreateCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.CreateResult;
import pl.piotrtrybala.database.engine.executor.database.results.ResultBuilder;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.StorageManager;

import java.util.List;

public class CreateCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(CreateCommandHandler.class.getName());

    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        CreateCommand createCommand = (CreateCommand) command;
        LOGGER.info("creating new namespace: {}", createCommand.getName());
        try {
            int id = StorageManager.getInstance().createNamespace(
                    context.getSession().getUser().getId(),
                    createCommand.getName()
            );
        } catch (RepositoryException e) {
            if (e.getCode() != RepositoryException.ErrorCode.NAMESPACE_ALREADY_EXISTS) {
                LOGGER.error("Could not create namespace: {}", e.getMessage());
                return new ErrorResult(Source.QUERY, Status.NOT_CREATED, Error.NAMESPACE_NOT_FOUND);
            }
        }

        CreateResult result = new CreateResult();
        result.setStatus(Status.OK);
        return result;
    }

    @Override
    public void after(EngineContext context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_CREATE))
        );
    }
}
