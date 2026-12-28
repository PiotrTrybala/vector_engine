package pl.piotrtrybala.database.engine.storage.types;

import pl.piotrtrybala.database.engine.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.engine.storage.StorageUtils;

import java.sql.Timestamp;
import java.util.HashMap;

public class Embedding {

    private int id = -1;
    private int namespaceId;
    private byte[] content;
    private String contentHash;
    private HashMap<String, Object> metadata;
    private String metadataHash;
    private boolean tombstone;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Embedding(int namespaceId, byte[] content, HashMap<String, Object> metadata) {
        this.namespaceId = namespaceId;
        this.content = content;
        this.metadata = metadata;
    }


    public Embedding(int id, int namespaceId, byte[] content, String contentHash, HashMap<String, Object> metadata, String metadataHash, boolean tombstone, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.namespaceId = namespaceId;
        this.content = content;
        this.contentHash = contentHash;
        this.metadata = metadata;
        this.metadataHash = metadataHash;
        this.tombstone = tombstone;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getNamespaceId() {
        return namespaceId;
    }

    public void setNamespaceId(int namespaceId) {
        this.namespaceId = namespaceId;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public HashMap<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(HashMap<String, Object> metadata) {
        this.metadata = metadata;
        this.metadataHash = EmbeddingUtils.sha256hash(
                StorageUtils.save(metadata)
        );
    }

    public String getMetadataHash() {
        return metadataHash;
    }

    public void setMetadataHash(String metadataHash) {
        this.metadataHash = metadataHash;
    }

    public boolean isTombstone() {
        return tombstone;
    }

    public void setTombstone(boolean tombstoneFlag) {
        this.tombstone = tombstoneFlag;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
