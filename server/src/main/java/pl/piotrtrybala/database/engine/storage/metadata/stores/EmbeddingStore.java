package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.List;

public interface EmbeddingStore extends Store<Embedding, Integer> {
    List<Embedding> findAll(int namespaceId) throws RepositoryException;
    List<Embedding> findAllWithPagination(int namespaceId, int limit, int offset) throws RepositoryException;
}