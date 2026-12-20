package pl.piotrtrybala.database.engine.storage;

import pl.piotrtrybala.database.engine.storage.impl.CollectionRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.impl.EmbeddingRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.repositories.CollectionRepository;
import pl.piotrtrybala.database.engine.storage.repositories.EmbeddingRepository;

public class MetadataStorage {

    private static MetadataStorage instance;

    private final CollectionRepository collectionRepository;
    private final EmbeddingRepository embeddingRepository;

    private MetadataStorage() {
        this.collectionRepository = new CollectionRepositoryImpl();
        this.embeddingRepository = new EmbeddingRepositoryImpl();
    }

    public static synchronized void initialize() {
        if (instance != null) {
            throw new IllegalStateException("MetadataStorage is already initialized");
        }
        instance = new MetadataStorage();
    }

    public static synchronized MetadataStorage getInstance() {
        if (instance == null) {
            throw new RuntimeException("MetadataStorage is not initialized");
        }
        return instance;
    }

    public CollectionRepository getCollectionRepository() {
        return collectionRepository;
    }

    public EmbeddingRepository getEmbeddingRepository() {
        return embeddingRepository;
    }
}
