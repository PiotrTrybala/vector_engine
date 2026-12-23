package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.UpdateEntityType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.types.UpdateCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.ExecutorException;
import pl.piotrtrybala.database.engine.executor.ExecutorUtils;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.UpdateResult;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.MetadataManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;
import java.util.Optional;

public class UpdateCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(UpdateCommandHandler.class.getName());

    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return new ErrorResult(Source.QUERY, Status.NO_QUERY, Error.QUERY);
        }

        UpdateCommand updateCommand = (UpdateCommand) command;

        Collection currentCollection = null;
        try {
            currentCollection = ExecutorUtils.selectCollection(context, updateCommand.getCollectionName());
        } catch (ExecutorException e) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        if (currentCollection == null) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        UpdateEntityType updateEntity = updateCommand.getType();

        if (updateEntity == UpdateEntityType.METADATA) {

            Expression where = updateCommand.getWhere();
            if (where == null) {
                List<Embedding> embeddings;
                try {
                    embeddings = StorageManager.getInstance().getMetadataManager().embeddings().findAll(
                            currentCollection.getId()
                    );
                } catch (RepositoryException e) {
                    LOGGER.error("Could not update embeddings: {}", e.getMessage());
                    return new ErrorResult(Source.QUERY, Status.NOT_UPDATED, Error.EMBEDDINGS_NOT_UPDATED);
                }

                try {
                    for (Embedding embedding : embeddings) {
                        embedding.setMetadata(updateCommand.getMetadata());
                        StorageManager.getInstance().getMetadataManager().embeddings().update(embedding);
                    }
                } catch (RepositoryException e) {
                    LOGGER.error("Could not update embeddings metadata: {}", e.getMessage());
                    return new ErrorResult(Source.QUERY, Status.NOT_UPDATED, Error.METADATA_NOT_UPDATED);
                }
            } else {
                Object idValue = where.getValue("id");
                Object embeddingValue = where.getValue("vector");

                if (idValue != null) {
                    int id = (int) idValue;

                    Embedding embedding = null;
                    try {
                        Optional<Embedding> e = StorageManager.getInstance().getMetadataManager().embeddings().findById(id);
                        if (e.isPresent()) {
                            embedding = e.get();
                        }
                    } catch (RepositoryException e) {
                        return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.EMBEDDING_NOT_FOUND);
                    }

                    if (embedding == null) {
                        return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.EMBEDDING_NOT_FOUND);
                    }

                    try {
                        embedding.setMetadata(updateCommand.getMetadata());
                        StorageManager.getInstance().getMetadataManager().embeddings().update(embedding);
                    } catch (RepositoryException e) {
                        return new ErrorResult(Source.QUERY, Status.NOT_UPDATED, Error.EMBEDDINGS_NOT_UPDATED);
                    }
                } else if (embeddingValue != null) {
                    float[] embedding = (float[]) embeddingValue;
                    return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_IMPLEMENTED);
                }
            }
        }

        UpdateResult result = new UpdateResult();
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
                new PermissionMiddleware(List.of(Permission.COLLECTION_UPDATE))
        );
    }
}
