package pl.piotrtrybala.database.engine.storage.metadata.sql;

import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.GroupStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.UsersGroupsStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.UserStore;
import pl.piotrtrybala.database.engine.storage.types.Group;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class SQLUsersGroupsStore implements UsersGroupsStore {

    private final UserStore userStore;
    private final GroupStore groupStore;

    public SQLUsersGroupsStore(UserStore userRepository, GroupStore groupStore) {
        this.userStore = userRepository;
        this.groupStore = groupStore;
    }

    @Override
    public Optional<User> user(int groupId) throws RepositoryException {
        String sql = "SELECT user_id FROM users_groups WHERE group_id = ?;";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) return Optional.empty();

                int userId = result.getInt("user_id");
                return userStore.findById(userId);
            }
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve group id: " + e.getMessage());
        }
    }

    @Override
    public Optional<Group> group(int userId) throws RepositoryException {
        String sql = "SELECT group_id FROM users_groups WHERE user_id = ?;";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet result = stmt.executeQuery()) {
                if (!result.next()) return Optional.empty();

                int groupId = result.getInt("gid");
                return groupStore.findById(groupId);
            }
        } catch (SQLException e) {
            throw new RepositoryException("failed to retrieve group id: " + e.getMessage());
        }
    }

    @Override
    public boolean insert(User user) throws RepositoryException {

        if (user.getGroup() == null) {
            throw new RepositoryException("group is not set for this user");
        }

        int userId = user.getId();
        Optional<Group> group = this.group(userId);
        if (group.isPresent()) {
            throw new RepositoryException("user is already in this group");
        }
        int groupId = group.get().getId();

        String sql = "INSERT INTO user_groups(user_id, group_id) VALUES (?, ?);";
        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, groupId);
            return stmt.executeUpdate() == 1;
        } catch(SQLException e) {
            throw new RepositoryException("failed to assign user to group: " + e.getMessage());
        }
    }
}
