package pl.piotrtrybala.database.engine.executor.database.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.UseTarget;
import pl.piotrtrybala.database.command.types.ShowCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.ResultBuilder;
import pl.piotrtrybala.database.engine.executor.database.results.ShowResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.types.Namespace;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;

public class ShowCommandHandler implements CommandHandler {
    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        ShowCommand showCommand = (ShowCommand) command;

        UseTarget useTarget = showCommand.getUseTarget();

        Namespace namespace = context.getCurrentCollection();

        if (useTarget == UseTarget.COLLECTION) {
            if (namespace == null) {
                return "Collection not selected"::toCharArray;
            }
            return new ShowResult(namespace, null, null, null);
        }

        if (useTarget == UseTarget.USER) {
            return new ShowResult(null, context.getSession().getUser(), null, null);
        }

        if (useTarget == UseTarget.COLLECTIONS) {
            List<Namespace> namespaceList;
            try {
                namespaceList = StorageManager.getInstance().getMetadataManager().collections().findAll(context.getSession().getUser().getId());
            } catch(RepositoryException e) {
                return "Could not retrieve collections"::toCharArray;
            }
            return new ShowResult(null, null, namespaceList, null);
        }
        if (namespace == null) {
            return "Current collection is not selected"::toCharArray;
        }
        List<Embedding> embeddings = null;

        try {
            embeddings = StorageManager.getInstance().getMetadataManager().embeddings().findAll(namespace.getId());
        } catch(RepositoryException e) {
            return "Could not list embeddings from current collection"::toCharArray;
        }

        return new ShowResult(null, null, null, embeddings);
    }

    @Override
    public void after(EngineContext context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_SHOW))
        );
    }
}
