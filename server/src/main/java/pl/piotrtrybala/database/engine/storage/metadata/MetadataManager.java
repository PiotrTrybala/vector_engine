package pl.piotrtrybala.database.engine.storage.metadata;

import pl.piotrtrybala.database.engine.storage.metadata.sql.NamespaceStoreImpl;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLEmbeddingStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.NamespaceStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.EmbeddingStore;

public class MetadataManager {

    private final NamespaceStore collectionRepository;
    private final EmbeddingStore embeddingRepository;

    public MetadataManager() {
        this.collectionRepository = new NamespaceStoreImpl();
        this.embeddingRepository = new SQLEmbeddingStore();
    }

    public NamespaceStore collections() {
        return this.collectionRepository;
    }

    public EmbeddingStore embeddings() {
        return this.embeddingRepository;
    }
}
