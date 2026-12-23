package pl.piotrtrybala.database.engine.storage;

import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.engine.storage.index.EmbeddingIndex;
import pl.piotrtrybala.database.engine.storage.index.DatabaseEmbeddingIndex;

public class StorageManager {

    private static int DEFAULT_M = 16;
    private static int DEFAULT_EF_CONSTRUCTION = 200;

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
            instance.embeddingIndex.save(
                    instance.config.getEmbeddingsIndexPath()
            );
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
}
