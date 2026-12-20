package pl.piotrtrybala.database.engine.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.UseCommand;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.engine.executor.async.results.UseResult;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.MetadataStorage;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Collection;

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

            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        collection.ifPresent(context::setCurrentCollection);

        UseResult result = new UseResult();
        result.setStatus(Status.OK);
        return result;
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
