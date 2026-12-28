package pl.piotrtrybala.database.engine.storage.metadata;

import pl.piotrtrybala.database.engine.storage.impl.NamespaceStoreImpl;
import pl.piotrtrybala.database.engine.storage.impl.EmbeddingStoreImpl;
import pl.piotrtrybala.database.engine.storage.metadata.stores.NamespaceStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.EmbeddingStore;

public class MetadataManager {

    private final NamespaceStore collectionRepository;
    private final EmbeddingStore embeddingRepository;

    public MetadataManager() {
        this.collectionRepository = new NamespaceStoreImpl();
        this.embeddingRepository = new EmbeddingStoreImpl();
    }

    public NamespaceStore collections() {
        return this.collectionRepository;
    }

    public EmbeddingStore embeddings() {
        return this.embeddingRepository;
    }
}
