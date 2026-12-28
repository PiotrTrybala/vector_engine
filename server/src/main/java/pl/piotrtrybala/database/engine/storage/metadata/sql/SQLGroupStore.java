package pl.piotrtrybala.database.engine.storage.metadata.sql;

import pl.piotrtrybala.database.engine.security.IPermissions;
import pl.piotrtrybala.database.engine.security.permissions.GroupedPermissions;
import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.GroupStore;
import pl.piotrtrybala.database.engine.storage.types.Group;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SQLGroupStore implements GroupStore {

    public SQLGroupStore() {}

    @Override
    public Optional<Group> findById(Integer id) throws RepositoryException {
        String sql = "SELECT * FROM groups WHERE id = ?";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("could not found group: " + id);

                String name = result.getString("name");
                String rawPerms = result.getString("permissions");
                IPermissions<String, String> permissions = new GroupedPermissions();
                try {
                    permissions = permissions.parse(rawPerms);
                } catch(Exception e) {
                    throw new RepositoryException("failed to parse permissions: " + e.getMessage());
                }
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");

                return Optional.of(new Group(id, name, permissions, createdAt, updatedAt));
            }

        } catch(SQLException e) {
            throw new RepositoryException("failed to retrieve group: " + id);
        }
    }

    @Override
    public Optional<Group> findByName(String name) throws RepositoryException {
        String sql = "SELECT * FROM groups WHERE name = ?";

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, name);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("could not found user: " + name);

                int id = result.getInt("id");
                String rawPerms = result.getString("permissions");
                IPermissions<String, String> permissions = new GroupedPermissions();
                try {
                    permissions = permissions.parse(rawPerms);
                } catch(Exception e) {
                    throw new RepositoryException("failed to parse permissions: " + e.getMessage());
                }
                Timestamp createdAt = result.getTimestamp("created_at");
                Timestamp updatedAt = result.getTimestamp("updated_at");

                return Optional.of(new Group(id, name, permissions, createdAt, updatedAt));
            }

        } catch(SQLException e) {
            throw new RepositoryException("failed to retrieve group: " + name);
        }
    }

    @Override
    public List<Group> findAll() throws RepositoryException {
        String sql = "SELECT * FROM groups;";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            List<Group> groups = new ArrayList<>();
            try(ResultSet result = stmt.executeQuery()) {
                while(result.next()) {
                    int id = result.getInt("id");
                    String name = result.getString("name");
                    String rawPerms = result.getString("permissions");
                    IPermissions<String, String> permissions = new GroupedPermissions();
                    try {
                        permissions = permissions.parse(rawPerms);
                    } catch(Exception e) {
                        throw new RepositoryException("failed to parse permissions: " + e.getMessage());
                    }
                    Timestamp createdAt = result.getTimestamp("created_at");
                    Timestamp updatedAt = result.getTimestamp("updated_at");

                    groups.add(new Group(id, name, permissions, createdAt, updatedAt));
                }
            }
            return groups;
        } catch (SQLException e) {
            throw new RepositoryException("failed to list all groups: " + e.getMessage());
        }
    }

    @Override
    public Integer insert(Group entity) throws RepositoryException {
        String sql = "INSERT INTO groups(name, permissions) VALUES (?, ?) RETURNING id;";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getPermissions().save());

            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) throw new RepositoryException("failed to create new group");
                return result.getInt("id");
            }
        } catch(SQLException e) {
            throw new RepositoryException("failed to create new group: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Group entity) throws RepositoryException {
        String sql = "UPDATE groups SET name = ?, permissions = ? WHERE id = ?;";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getName());
            stmt.setString(2, entity.getPermissions().save());
            stmt.setInt(3, entity.getId());

            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to create group: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(Integer id) throws RepositoryException {
        String sql = "DELETE FROM groups WHERE id = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setInt(1, id);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to delete group: " + e.getSQLState() + ", " + e.getMessage());
        }
    }

    public boolean delete(String name) throws RepositoryException {
        String sql = "DELETE FROM groups WHERE name = ?";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setString(1, name);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RepositoryException("failed to create group: " + e.getMessage());
        }
    }
}
