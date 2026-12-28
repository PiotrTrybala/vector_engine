package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Collection;

import java.util.List;
import java.util.Optional;

public interface NamespaceStore extends Store<Collection, Integer> {
    Optional<Collection> findById(int userId, String name) throws RepositoryException;
    List<Collection> findAll(int userId) throws RepositoryException;
    void delete(int userId, String name) throws RepositoryException;
}