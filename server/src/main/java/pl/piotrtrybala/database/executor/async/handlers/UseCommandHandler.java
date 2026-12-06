package pl.piotrtrybala.database.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.UseCommand;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.base.Status;
import pl.piotrtrybala.database.executor.async.results.UseResult;
import pl.piotrtrybala.database.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.security.permissions.Permission;
import pl.piotrtrybala.database.storage.MetadataStorage;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Collection;

import java.util.List;
import java.util.Optional;

public class UseCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(UseCommandHandler.class.getName());

    @Override
    public AsyncResult handle(Context context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        UseCommand useCommand = (UseCommand) command;

        Optional<Collection> collection;
        try {
            collection = MetadataStorage.getInstance().getCollectionRepository().findById(
                    context.getSession().getUser().getId(),
                    useCommand.getCollectionName()
            );
        } catch(RepositoryException e) {
            LOGGER.error("could not find collection: {}", e.getMessage());
            return "Could not find collection"::toCharArray;
        }

        collection.ifPresent(context::setCurrentCollection);

        return new UseResult();
    }

    @Override
    public void after(Context context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_USE))
        );
    }
}
