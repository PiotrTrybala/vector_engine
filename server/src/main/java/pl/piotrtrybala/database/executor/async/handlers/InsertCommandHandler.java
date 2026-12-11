package pl.piotrtrybala.database.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.InsertCommand;
import pl.piotrtrybala.database.embeddings.embedder.Embedder;
import pl.piotrtrybala.database.embeddings.embedder.EmbedderException;
import pl.piotrtrybala.database.embeddings.embedder.EmbeddingManager;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.ExecutorException;
import pl.piotrtrybala.database.executor.ExecutorUtils;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.InsertResult;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.base.Status;
import pl.piotrtrybala.database.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.security.permissions.Permission;
import pl.piotrtrybala.database.storage.MetadataStorage;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Collection;
import pl.piotrtrybala.database.storage.types.Embedding;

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
            return ("This datatype is not supported: " + insertCommand.getType().toString())::toCharArray;
        }

        Collection currentCollection = null;
        try {
            currentCollection = ExecutorUtils.selectCollection(context, insertCommand.getCollectionName());
        } catch (ExecutorException e) {
            throw new RuntimeException(e);
        }

        if (currentCollection == null) {
            LOGGER.error("Could not find collection: {}", insertCommand.getCollectionName());
            return ("Could not find this collection: " + insertCommand.getCollectionName())::toCharArray;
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
