package pl.piotrtrybala.database.engine.storage.metadata;

import pl.piotrtrybala.database.engine.storage.impl.CollectionRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.impl.EmbeddingRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.metadata.repositories.CollectionRepository;
import pl.piotrtrybala.database.engine.storage.metadata.repositories.EmbeddingRepository;

public class MetadataManager {

    private final CollectionRepository collectionRepository;
    private final EmbeddingRepository embeddingRepository;

    public MetadataManager() {
        this.collectionRepository = new CollectionRepositoryImpl();
        this.embeddingRepository = new EmbeddingRepositoryImpl();
    }

    public CollectionRepository collections() {
        return this.collectionRepository;
    }

    public EmbeddingRepository embeddings() {
        return this.embeddingRepository;
    }
}
