package pl.piotrtrybala.database.engine.storage;

import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.engine.storage.index.EmbeddingIndex;
import pl.piotrtrybala.database.engine.storage.index.DatabaseEmbeddingIndex;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.Optional;

public class StorageManager {

    private static final int DEFAULT_M = 16;
    private static final int DEFAULT_EF_CONSTRUCTION = 200;

    private static StorageManager instance;

    private final EmbeddingIndex embeddingIndex;
    private final MetadataManager metadataManager;

    private final EntrypointConfig.EmbedderConfig config;

    public static synchronized void init(EntrypointConfig.EmbedderConfig config) {

        if (instance != null) {
            throw new IllegalStateException("StorageManager instance is initialized");
        }
        instance = new StorageManager(config);
    }

    public static synchronized StorageManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("StorageManager is not initialized");
        }
        return instance;
    }

    public synchronized void snapshot() {
        try {
            instance.embeddingIndex.save();
        } catch (Exception e) {
            throw new IllegalStateException("could not create snapshot: " + e.getMessage());
        }
    }

    public static synchronized void shutdown() {
        if (instance == null) {
            throw new IllegalStateException("StorageManager is not initialized");
        }
        instance.snapshot();
    }

    private StorageManager(EntrypointConfig.EmbedderConfig config) {
        this.config = config;
        this.embeddingIndex = new DatabaseEmbeddingIndex(
                config.getEmbeddingsIndexPath(),
                config.getMaxIndexElementCount(),
                config.getEmbeddingDimensions(),
                DEFAULT_M,
                DEFAULT_EF_CONSTRUCTION
        );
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
