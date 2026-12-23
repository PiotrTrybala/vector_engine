package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.SelectType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.types.SelectCommand;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.index.EmbeddingIndex;
import pl.piotrtrybala.database.engine.embedder.EmbeddersManager;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.ExecutorException;
import pl.piotrtrybala.database.engine.executor.ExecutorUtils;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.ResultBuilder;
import pl.piotrtrybala.database.engine.executor.database.results.SelectResult;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.MetadataManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SelectCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(SelectCommandHandler.class.getName());

    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        SelectCommand selectCommand = (SelectCommand) command;

        SelectType selectType = selectCommand.getType();
        Expression where = selectCommand.getWhere();

        int limit = selectCommand.getLimit();
        int offset = selectCommand.getOffset();

        Collection currentCollection = null;
        try {
            currentCollection = ExecutorUtils.selectCollection(context, selectCommand.getCollectionName());
        } catch (ExecutorException e) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        if (currentCollection == null) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        if (where == null) {
            LOGGER.info("select without where clause");

            List<Embedding> embeddings;
            try {
                embeddings = StorageManager.getInstance().getMetadataManager().embeddings().findAllWithPaging(
                        currentCollection.getId(),
                        limit,
                        offset
                );
                LOGGER.info("retrieved list of {} embeddings", embeddings.size());
                return new SelectResult(selectType, selectCommand, embeddings);
            } catch (RepositoryException e) {
                LOGGER.error("could not retrieve embeddings: {}", e.getMessage());
                return new ErrorResult(Source.QUERY, Status.NO_DATA, Error.EMBEDDINGS_NOT_FOUND);
            }
        } else {
            LOGGER.info("select with where clause");
            Object vectorValue = where.getValue("vector");
            if (vectorValue != null) {
                float[] vector = (float[]) vectorValue;

                List<EmbeddingIndex.SearchResult> results = StorageManager.getInstance().getEmbeddingIndex().search(vector, limit);

                List<Embedding> embeddings = new ArrayList<>();

                for (EmbeddingIndex.SearchResult result : results) {
                    try {
                        Optional<Embedding> embedding = StorageManager.getInstance().getMetadataManager().embeddings().findById(result.id());
                        embedding.ifPresent(embeddings::add);
                    } catch (RepositoryException e) {
                        return new ErrorResult(Source.QUERY, Status.NOT_IN_SYNC, Error.NOT_IN_SYNC);
                    }
                }

                SelectResult result = new SelectResult(selectType, selectCommand, embeddings);
                result.setStatus(Status.OK);
                return result;
            } else {
                return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_SUPPORTED);
            }
        }
    }

    @Override
    public void after(EngineContext context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_SELECT))
        );
    }
}
