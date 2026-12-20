package pl.piotrtrybala.database.engine.storage.repositories;

import pl.piotrtrybala.database.engine.storage.Repository;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public interface UserRepository extends Repository<User, Integer> {
    Optional<User> findByUsername(String username) throws RepositoryException;
}
