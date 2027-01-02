package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.DeleteEntityType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.types.DeleteCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.ExecutorUtils;
import pl.piotrtrybala.database.engine.executor.database.results.DeleteResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.base.ErrorResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.types.Namespace;

import java.util.List;

public class DeleteCommandHandler implements CommandHandler{

    private static final Logger LOGGER = LogManager.getLogger(DeleteCommandHandler.class);

    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return new ErrorResult(Source.QUERY, Status.NO_QUERY, Error.QUERY);
        }

        DeleteCommand deleteCommand = (DeleteCommand) command;

        Namespace currentNamespace = null;
        try {
            currentNamespace = ExecutorUtils.selectNamespace(context, deleteCommand.getNamespaceName());
        } catch (RepositoryException e) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.NAMESPACE_NOT_FOUND);
        }

        if (currentNamespace == null) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.NAMESPACE_NOT_FOUND);
        }

        DeleteEntityType deleteEntityType = deleteCommand.getType();
        if (deleteEntityType == DeleteEntityType.EMBEDDING) {

            Expression where = deleteCommand.getWhere();

            if (where == null) {
                return new ErrorResult(Source.QUERY, Status.INVALID, Error.WHERE_REQUIRED);
            }

            Object idValue = where.getValue("id");
            if (idValue == null) {
                return new ErrorResult(Source.QUERY, Status.INVALID, Error.NO_ID);
            }

            int id = (int) idValue;
            try {
                StorageManager.getInstance().getMetadataManager().embeddings().delete(id);
            } catch (RepositoryException e) {
                LOGGER.error("failed to delete embedding from index: {}", e.getMessage());
                return new ErrorResult(Source.QUERY, Status.NOT_DELETED, Error.FAILED_TO_DELETE);
            }

        } else {
            return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_SUPPORTED);
        }

        DeleteResult result = new DeleteResult();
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
                new PermissionMiddleware(List.of(Permission.COLLECTION_DELETE))
        );
    }
}
