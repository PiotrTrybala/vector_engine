package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;

public interface InfoStore {
    long getSequence() throws RepositoryException;
    void updateSequence(long newSeq) throws RepositoryException;
}
