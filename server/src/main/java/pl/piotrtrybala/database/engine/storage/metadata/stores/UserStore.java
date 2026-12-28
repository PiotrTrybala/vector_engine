package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public interface UserStore extends Store<User, Integer> {
    Optional<User> findByUsername(String username) throws RepositoryException;
}
