package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;

public interface EmbeddingStore extends Store<Embedding, Integer> {
    List<Embedding> findAll(int collectionId) throws RepositoryException;
    List<Embedding> findAllWithPaging(int collectionId, int limit, int offset) throws RepositoryException;
}