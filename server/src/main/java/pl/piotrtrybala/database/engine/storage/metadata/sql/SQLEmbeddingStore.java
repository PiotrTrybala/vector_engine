package pl.piotrtrybala.database.engine.storage.metadata.sql;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.engine.embedder.EmbeddingUtils;
import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.StorageUtils;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.EmbeddingStore;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class SQLEmbeddingStore implements EmbeddingStore {

    private final Logger LOGGER = LogManager.getLogger(SQLEmbeddingStore.class.getName());

    public SQLEmbeddingStore() {}

    @Override
    public Optional<Embedding> findById(Integer id) throws RepositoryException {
        String sql = "SELECT * FROM embeddings WHERE id = ? and tombstone_flag = 0";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                int namespaceId = result.getInt("namespace_id");
                byte[] content = result.getBytes("content");
                String contentHash = result.getString("content_hash");
                HashMap<String, Object> metadata = StorageUtils.parse(result.getBytes("metadata"));
                String metadataHash = result.getString("metadata_hash");
                boolean tombstone = result.getBoolean("tombstone_flag");
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");

                return Optional.of(new Embedding(id, namespaceId, content, contentHash, metadata, metadataHash, tombstone, createdAt, updatedAt));
            } else {
                throw new RepositoryException("embedding could not be found");
            }

        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve embedding with id: " + id);
        }
    }

    @Override
    public List<Embedding> findAll() throws RepositoryException {
        throw new RepositoryException("not implemented");
    }

    @Override
    public List<Embedding> findAll(int namespaceId) throws RepositoryException {
        String sql = "SELECT * FROM embeddings WHERE namespace_id = ? and tombstone_flag = 0";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            List<Embedding> embeddings = new ArrayList<>();
            stmt.setInt(1, namespaceId);

            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("id");
                    byte[] content = result.getBytes("content");
                    String contentHash = result.getString("content_hash");
                    HashMap<String, Object> metadata = StorageUtils.parse(result.getBytes("metadata"));
                    String metadataHash = result.getString("metadata_hash");
                    boolean tombstone = result.getBoolean("tombstone_flag");
                    Timestamp createdAt = result.getTimestamp("created_at");
                    Timestamp updatedAt = result.getTimestamp("updated_at");

                    embeddings.add(new Embedding(id, namespaceId, content, contentHash, metadata, metadataHash, tombstone, createdAt, updatedAt));
                }
            }

            return embeddings;
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve embeddings");
        }
    }

    @Override
    public List<Embedding> findAllWithPagination(int namespaceId, int limit, int offset) throws RepositoryException {
        String sql = "SELECT * FROM embeddings WHERE namespace_id = ? and tombstone_flag = 0 and id > ? limit ?";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            List<Embedding> embeddings = new ArrayList<>();
            stmt.setInt(1, namespaceId);
            stmt.setInt(2, offset);
            stmt.setInt(3, limit);

            try (ResultSet result = stmt.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("id");
                    byte[] content = result.getBytes("content");
                    String contentHash = result.getString("content_hash");
                    HashMap<String, Object> metadata = StorageUtils.parse(result.getBytes("metadata"));
                    String metadataHash = result.getString("metadata_hash");
                    boolean tombstone = result.getBoolean("tombstone_flag");
                    Timestamp createdAt = result.getTimestamp("created_at");
                    Timestamp updatedAt = result.getTimestamp("updated_at");

                    embeddings.add(new Embedding(id, namespaceId, content, contentHash, metadata, metadataHash, tombstone, createdAt, updatedAt));
                }
            }

            return embeddings;
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve embeddings");
        }
    }

    @Override
    public Integer insert(Embedding entity) throws RepositoryException {
        String sql = "INSERT INTO embeddings(namespace_id, content, content_hash, metadata, metadata_hash, tombstone_flag) VALUES (?, ?, ?, ?, ?, ?) RETURNING id, created_at, updated_at;";

        byte[] content = entity.getContent();
        HashMap<String, Object> metadata = entity.getMetadata();
        String contentHash = EmbeddingUtils.sha256hash(content);
        byte[] parsedMetadata = StorageUtils.save(metadata);
        String metadataHash = EmbeddingUtils.sha256hash(parsedMetadata);

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, entity.getNamespaceId());
            stmt.setBytes(2, entity.getContent());
            stmt.setString(3, contentHash);
            stmt.setBytes(4, parsedMetadata);
            stmt.setString(5, metadataHash);
            stmt.setBoolean(6, false);

            try (ResultSet inserted = stmt.executeQuery()) {
                if (!inserted.next()) {
                    throw new RepositoryException("Failed to create embedding: no row returned");
                }
                return inserted.getInt("id");
            }
        } catch (SQLException e) {
            throw new RepositoryException("failed to insert new embedding: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Embedding entity) throws RepositoryException {
        String sql = "UPDATE embeddings SET namespace_id = ?, content = ?, content_hash = ?, metadata = ?, metadata_hash = ?, tombstone_flag = ? WHERE id = ?";
        String contentHash = EmbeddingUtils.sha256hash(entity.getContent());
        byte[] parsedMetadata = StorageUtils.save(entity.getMetadata());
        String metadataHash = EmbeddingUtils.sha256hash(parsedMetadata);

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, entity.getNamespaceId());
            stmt.setBytes(2, entity.getContent());
            stmt.setString(3, contentHash);
            stmt.setBytes(4, parsedMetadata);
            stmt.setString(5, metadataHash);
            stmt.setInt(6, entity.getId());
            stmt.setBoolean(7, entity.isTombstone());

            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.error("failed to update embedding: {}", e.getMessage());
            throw new RepositoryException("failed to update embedding");
        }
    }

    @Override
    public boolean delete(Integer id) throws RepositoryException {
        String sql = "UPDATE embeddings SET tombstone_flag = 1 WHERE id = ?;";
        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to update embedding: " + e.getMessage());
        }
    }
}
