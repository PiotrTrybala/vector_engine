package pl.piotrtrybala.database.engine.storage.repositories;

import pl.piotrtrybala.database.engine.storage.Repository;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;

public interface EmbeddingRepository extends Repository<Embedding, Integer> {
    List<Embedding> findAll(int collectionId) throws RepositoryException;
    List<Embedding> findAllWithPaging(int collectionId, int limit, int offset) throws RepositoryException;
}