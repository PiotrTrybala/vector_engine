package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Group;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public interface UsersGroupsStore {
    Optional<User> user(int groupId) throws RepositoryException;
    Optional<Group> group(int userId) throws RepositoryException;

    boolean insert(User user) throws RepositoryException;
}
