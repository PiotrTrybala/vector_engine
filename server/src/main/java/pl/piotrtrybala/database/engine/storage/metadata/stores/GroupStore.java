package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Group;

import java.util.Optional;

public interface GroupStore extends Store<Group, Integer> {
    Optional<Group> findByName(String name) throws RepositoryException;
}
