package pl.piotrtrybala.database.engine.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.InsertCommand;
import pl.piotrtrybala.database.embedder.Embedder;
import pl.piotrtrybala.database.embedder.EmbedderException;
import pl.piotrtrybala.database.embedder.EmbeddingManager;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.ExecutorException;
import pl.piotrtrybala.database.engine.executor.ExecutorUtils;
import pl.piotrtrybala.database.engine.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.executor.async.results.InsertResult;
import pl.piotrtrybala.database.engine.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.MetadataStorage;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;

public class InsertCommandHandler implements CommandHandler{

    private static final Logger LOGGER = LogManager.getLogger(InsertCommandHandler.class.getName());

    @Override
    public AsyncResult handle(Context context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        InsertCommand insertCommand = (InsertCommand) command;
        LOGGER.info("inserting new embedding into {}", insertCommand.getCollectionName());
        Embedder embedder = null;
        try {
            embedder = EmbeddingManager.getInstance().getEmbedder(insertCommand.getType());
        } catch(EmbedderException e) {
            return new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.INVALID_DATATYPE);
        }

        Collection currentCollection = null;
        try {
            currentCollection = ExecutorUtils.selectCollection(context, insertCommand.getCollectionName());
        } catch (ExecutorException e) {
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        if (currentCollection == null) {
            LOGGER.error("Could not find collection: {}", insertCommand.getCollectionName());
            return new ErrorResult(Source.QUERY, Status.NOT_FOUND, Error.COLLECTION_NOT_FOUND);
        }

        int id = -1;
        float[] vector = null;
        try {
            vector = embedder.create(insertCommand.getData());
            LOGGER.info("creating new embedding vector");
            id = MetadataStorage.getInstance().getEmbeddingRepository().insert(
                    new Embedding(
                            currentCollection.getId(),
                            insertCommand.getData(),
                            ExecutorUtils.emptyMetadata()
                    )
            );
            LOGGER.info("adding {} to index", id);
            EmbeddingManager.getInstance().getIndex().add(id, vector);
        } catch(RepositoryException e) {
            LOGGER.error("Could not insert embedding into collection: {}", e.getMessage());
            return ("Could not insert embedding into collection: " + e.getMessage())::toCharArray;
        }
        InsertResult result = new InsertResult(id, vector);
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
                new PermissionMiddleware(List.of(Permission.COLLECTION_INSERT))
        );
    }
}
