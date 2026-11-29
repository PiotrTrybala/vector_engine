package pl.piotrtrybala.database.storage.repositories;

import pl.piotrtrybala.database.storage.Repository;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.types.Embedding;

import java.util.List;

public interface EmbeddingRepository extends Repository<Embedding, Integer> {
    List<Embedding> findAll(int collectionId) throws RepositoryException;
    List<Embedding> findAllWithPaging(int collectionId, int limit, int offset) throws RepositoryException;
}