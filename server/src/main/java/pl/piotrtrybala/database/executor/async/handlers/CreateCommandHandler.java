package pl.piotrtrybala.database.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.CreateCommand;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.CreateResult;
import pl.piotrtrybala.database.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.base.Status;
import pl.piotrtrybala.database.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.security.permissions.Permission;
import pl.piotrtrybala.database.storage.MetadataStorage;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Collection;

import java.util.List;

public class CreateCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(CreateCommandHandler.class.getName());

    @Override
    public AsyncResult handle(Context context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        CreateCommand createCommand = (CreateCommand) command;
        LOGGER.info("creating new collection: {}", createCommand.getName());
        try {
            MetadataStorage.getInstance().getCollectionRepository().insert(new Collection(
               context.getSession().getUser().getId(),
               createCommand.getName()
            ));
        } catch(RepositoryException e) {
            LOGGER.error("Could not create collection: {}", e.getMessage());
            return ("Could not create collection: " + e.getMessage())::toCharArray;
        }

        return new CreateResult(createCommand.getName());
    }

    @Override
    public void after(Context context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_CREATE))
        );
    }
}
