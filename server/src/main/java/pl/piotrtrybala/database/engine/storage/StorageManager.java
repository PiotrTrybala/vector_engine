package pl.piotrtrybala.database.engine.storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.engine.storage.index.EmbeddingIndex;
import pl.piotrtrybala.database.engine.storage.index.DatabaseEmbeddingIndex;
import pl.piotrtrybala.database.engine.storage.metadata.MetadataManager;
import pl.piotrtrybala.database.engine.storage.metadata.MetadataSchemaLoader;
import pl.piotrtrybala.database.engine.storage.metadata.SchemaLoader;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class StorageManager {

    private static final Logger LOGGER = LogManager.getLogger(StorageManager.class);

    private static final int DEFAULT_M = 16;
    private static final int DEFAULT_EF_CONSTRUCTION = 200;

    private static StorageManager instance;

    private final SchemaLoader schemaLoader;

    private final EmbeddingIndex embeddingIndex;
    private final MetadataManager metadataManager;

    private final EntrypointConfig.EmbedderConfig config;

    public static synchronized void init(EntrypointConfig.EmbedderConfig config) {

        if (instance != null) {
            throw new IllegalStateException("StorageManager instance is initialized");
        }
        instance = new StorageManager(config);
        LOGGER.info("initializing storage manager...");
    }

    public static synchronized StorageManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("StorageManager is not initialized");
        }
        return instance;
    }

    public synchronized void snapshot() {
        try {
            LOGGER.info("creating index snapshot...");
            instance.embeddingIndex.save();
        } catch (Exception e) {
            LOGGER.error("failed to create index snapshot: {}", e.getMessage());
            throw new IllegalStateException("could not create snapshot: " + e.getMessage());
        }
    }

    public static synchronized void shutdown() {
        LOGGER.info("shutting down storage manager...");
        if (instance == null) {
            throw new IllegalStateException("StorageManager is not initialized");
        }
        instance.snapshot();
    }

    private StorageManager(EntrypointConfig.EmbedderConfig config) {
        this.config = config;
        this.schemaLoader = new MetadataSchemaLoader();

        File indexFile = new File(config.getEmbeddingsIndexPath());
        if (indexFile.exists()) {
            LOGGER.info("found index at {}", config.getEmbeddingsIndexPath());
            this.embeddingIndex = new DatabaseEmbeddingIndex(config.getEmbeddingsIndexPath());
        } else {
            LOGGER.info("no index found, creating new index at {}", config.getEmbeddingsIndexPath());
            this.embeddingIndex = new DatabaseEmbeddingIndex(
                    config.getEmbeddingsIndexPath(),
                    config.getMaxIndexElementCount(),
                    config.getEmbeddingDimensions(),
                    DEFAULT_M,
                    DEFAULT_EF_CONSTRUCTION
            );
        }

        try {
            schemaLoader.load();
        } catch(SQLException | IOException e) {
            LOGGER.error("could not load metadata schema: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        this.metadataManager = new MetadataManager();
    }

    public EmbeddingIndex getEmbeddingIndex() {
        return embeddingIndex;
    }

    public MetadataManager getMetadataManager() {
        return metadataManager;
    }

    public int insert(Embedding embedding, float[] vector) throws RepositoryException {
        int id = this.metadataManager.embeddings().insert(embedding);
        this.embeddingIndex.add(id, vector);
        return id;
    }

    public Collection collection(int userId, String collectionName) throws RepositoryException {
        return this.metadataManager.collections().findById(userId, collectionName).orElseThrow(() -> new RepositoryException("collection was not found"));
    }

    public Collection createCollection(int userId, String collectionName) throws RepositoryException {
        int id = this.metadataManager.collections().insert(new Collection(userId, collectionName));
        return this.collection(userId, collectionName);
    }
}
