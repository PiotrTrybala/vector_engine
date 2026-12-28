package pl.piotrtrybala.database.engine.storage.metadata;

import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLNamespaceStore;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLEmbeddingStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.NamespaceStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.EmbeddingStore;

public class MetadataManager {

    private final NamespaceStore namespaceStore;
    private final EmbeddingStore embeddingStore;

    public MetadataManager() {
        this.namespaceStore = new SQLNamespaceStore();
        this.embeddingStore = new SQLEmbeddingStore();
    }

    public NamespaceStore namespaces() {
        return this.namespaceStore;
    }

    public EmbeddingStore embeddings() {
        return this.embeddingStore;
    }
}
