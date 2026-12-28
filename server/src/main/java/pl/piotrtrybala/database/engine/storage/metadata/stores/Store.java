package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;

import java.util.List;
import java.util.Optional;

public interface Store<T, I> {

    Optional<T> findById(I id) throws RepositoryException;

    List<T> findAll() throws RepositoryException;

    I insert(T entity) throws RepositoryException;

    boolean update(T entity) throws RepositoryException;

    boolean delete(I id) throws RepositoryException;
}

