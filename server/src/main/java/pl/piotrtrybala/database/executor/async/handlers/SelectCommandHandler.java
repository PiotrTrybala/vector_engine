package pl.piotrtrybala.database.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.SelectType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.types.SelectCommand;
import pl.piotrtrybala.database.embeddings.embedder.EmbeddingIndex;
import pl.piotrtrybala.database.embeddings.embedder.EmbeddingManager;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.ExecutorException;
import pl.piotrtrybala.database.executor.ExecutorUtils;
import pl.piotrtrybala.database.executor.async.results.base.*;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.SelectResult;
import pl.piotrtrybala.database.executor.async.results.base.Error;
import pl.piotrtrybala.database.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.security.permissions.Permission;
import pl.piotrtrybala.database.storage.MetadataStorage;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Collection;
import pl.piotrtrybala.database.storage.types.Embedding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class SelectCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(SelectCommandHandler.class.getName());

    @Override
    public AsyncResult handle(Context context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        SelectCommand selectCommand = (SelectCommand) command;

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
            SelectType selectType = selectCommand.getType();

            List<Embedding> embeddings;
            try {
                embeddings = MetadataStorage.getInstance().getEmbeddingRepository().findAllWithPaging(
                        currentCollection.getId(),
                        limit,
                        offset
                );
                LOGGER.info("retrieved list of {} embeddings", embeddings.size());
            } catch (RepositoryException e) {
                LOGGER.error("could not retrieve embeddings: {}", e.getMessage());
                return new ErrorResult(Source.QUERY, Status.NO_DATA, Error.EMBEDDINGS_NOT_FOUND);
            }

            if (selectType == SelectType.ALL) {
                // implement select all operation
                return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_IMPLEMENTED);
            } else if (selectType == SelectType.METADATA) {
                List<String> keys = selectCommand.getMetadata();
                List<HashMap<String, Object>> metadataList = null;
                try {
                    metadataList = ExecutorUtils.selectMetadataFromEmbeddings(
                            embeddings,
                            keys,
                            true
                    );
                } catch (ExecutorException e) {
                    return new ErrorResult(Source.QUERY, Status.NO_DATA, Error.EMBEDDINGS_NOT_FOUND);
                }

                SelectResult result = new SelectResult(metadataList, null);
                result.setStatus(Status.OK);
                return result;
            } else if (selectType == SelectType.TEXT) {
                List<HashMap<String, Object>> embeddingsText = ExecutorUtils.selectEmbeddingsText(embeddings);
                SelectResult result = new SelectResult(embeddingsText, null);
                result.setStatus(Status.OK);
                return result;
            }
        } else {
            LOGGER.info("select with where clause");
            Object vectorValue = where.getValue("vector");
            if (vectorValue != null) {
                float[] vector = (float[]) vectorValue;

                List<EmbeddingIndex.IndexSearchResult> results = EmbeddingManager.getInstance().getIndex().search(vector, limit);

                List<Embedding> embeddings = new ArrayList<>();

                for (EmbeddingIndex.IndexSearchResult result : results) {
                    try {
                        Optional<Embedding> embedding = MetadataStorage.getInstance().getEmbeddingRepository().findById(result.id());
                        embedding.ifPresent(embeddings::add);
                    } catch (RepositoryException e) {
                        return new ErrorResult(Source.QUERY, Status.NOT_IN_SYNC, Error.NOT_IN_SYNC);
                    }
                }

                SelectResult result = new SelectResult(null, embeddings);
                result.setStatus(Status.OK);
                return result;
            } else {
                return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_SUPPORTED);
            }
        }

        return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_SUPPORTED);
    }

    @Override
    public void after(Context context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(
                new AuthMiddleware(),
                new PermissionMiddleware(List.of(Permission.COLLECTION_SELECT))
        );
    }
}
