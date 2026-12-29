package pl.piotrtrybala.database.engine.storage.metadata.sql;

import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.NamespaceStore;
import pl.piotrtrybala.database.engine.storage.types.Namespace;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.sqlite.core.Codes.SQLITE_CONSTRAINT;

public class SQLNamespaceStore implements NamespaceStore {

    public SQLNamespaceStore() {}

    @Override
    public Optional<Namespace> findById(Integer id) throws RepositoryException {

        String sql = "SELECT * FROM namespaces WHERE id = ?";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("failed to retrieve namespace: " + id);
                int userId = result.getInt("user_id");
                String name = result.getString("name");
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");

                return Optional.of(new Namespace(id, userId, name, createdAt, updatedAt));
            }
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve namespace: " + id);
        }
    }

    @Override
    public Optional<Namespace> findById(int userId, String name) throws RepositoryException {
        String sql = "SELECT * FROM namespaces WHERE user_id = ? AND name = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, name);

            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("could not find namespace: " + name);
                int id = result.getInt("id");
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");

                return Optional.of(new Namespace(id, userId, name, createdAt, updatedAt));
            }
        } catch (SQLException e) {
            throw new RepositoryException("could not find namespace: " + name);
        }
    }

    @Override
    public List<Namespace> findAll() throws RepositoryException {
        throw new RepositoryException("not implemented");
    }

    @Override
    public List<Namespace> findAll(int userId) throws RepositoryException {

        String sql = "SELECT * FROM namespaces WHERE user_id = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            List<Namespace> namespaces = new ArrayList<>();

            stmt.setInt(1, userId);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("could not retrieve namespaces");
                int id = result.getInt("id");
                String name = result.getString("name");
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");
                namespaces.add(new Namespace(id, userId, name, createdAt, updatedAt));
            }

            return namespaces;
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve namespaces");
        }
    }

    @Override
    public Integer insert(Namespace entity) throws RepositoryException {
        String sql = "INSERT INTO namespaces(user_id, name) VALUES (?, ?) RETURNING id, created_at, updated_at;";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, entity.getUserId());
            stmt.setString(2, entity.getName());

            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) {
                    throw new RepositoryException("failed to create namespace");
                }
                return result.getInt("id");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == SQLITE_CONSTRAINT
                    && e.getMessage().contains("UNIQUE constraint failed")) {
                throw new RepositoryException(RepositoryException.ErrorCode.NAMESPACE_ALREADY_EXISTS,
                        "namespace already exists: " + entity.getName(), e);
            }
            throw new RepositoryException("failed to create namespace");
        }
    }

    @Override
    public boolean update(Namespace entity) throws RepositoryException {
        String sql = "UPDATE namespaces SET user_id = ? WHERE id = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, entity.getUserId());
            stmt.setString(2, entity.getName());
            stmt.setInt(3, entity.getId());
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to create namespace: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(Integer id) throws RepositoryException {
        String sql = "DELETE FROM namespaces WHERE id = ?";
        try (PreparedStatement stmt = ConnectionManager.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to delete namespace: " + e.getMessage());
        }
    }

    @Override
    public void delete(int userId, String name) throws RepositoryException {
        String sql = "DELETE FROM collection WHERE user_id = ? AND name = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, name);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("failed to delete user: " + e.getMessage());
        }
    }
}
