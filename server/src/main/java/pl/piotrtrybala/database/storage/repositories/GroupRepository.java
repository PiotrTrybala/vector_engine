package pl.piotrtrybala.database.storage.repositories;

import pl.piotrtrybala.database.storage.Repository;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Group;

import java.util.Optional;

public interface GroupRepository extends Repository<Group, Integer> {
    Optional<Group> findByName(String name) throws RepositoryException;
}
