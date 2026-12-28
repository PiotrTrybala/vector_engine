package pl.piotrtrybala.database.engine.storage.metadata.repositories;

import pl.piotrtrybala.database.engine.storage.RepositoryException;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {

    Optional<T> findById(ID id) throws RepositoryException;

    List<T> findAll() throws RepositoryException;

    ID insert(T entity) throws RepositoryException;

    boolean update(T entity) throws RepositoryException;

    boolean delete(ID id) throws RepositoryException;

}

