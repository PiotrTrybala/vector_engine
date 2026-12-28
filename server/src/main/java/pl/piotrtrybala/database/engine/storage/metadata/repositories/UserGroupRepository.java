package pl.piotrtrybala.database.engine.storage.metadata.repositories;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Group;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public interface UserGroupRepository {
    Optional<User> getUserByGroupId(int groupId) throws RepositoryException;
    Optional<Group> getGroupByUserId(int userId) throws RepositoryException;

    boolean insertUserGroup(User user) throws RepositoryException;
}
