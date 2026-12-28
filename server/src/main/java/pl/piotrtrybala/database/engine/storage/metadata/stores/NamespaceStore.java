package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Namespace;

import java.util.List;
import java.util.Optional;

public interface NamespaceStore extends Store<Namespace, Integer> {
    Optional<Namespace> findById(int userId, String name) throws RepositoryException;
    List<Namespace> findAll(int userId) throws RepositoryException;
    void delete(int userId, String name) throws RepositoryException;
}