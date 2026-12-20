package pl.piotrtrybala.database.engine.storage.repositories;

import pl.piotrtrybala.database.engine.storage.Repository;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Group;

import java.util.Optional;

public interface GroupRepository extends Repository<Group, Integer> {
    Optional<Group> findByName(String name) throws RepositoryException;
}
