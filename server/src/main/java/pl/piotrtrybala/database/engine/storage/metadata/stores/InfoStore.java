package pl.piotrtrybala.database.engine.storage.metadata.stores;

import pl.piotrtrybala.database.engine.storage.RepositoryException;

public interface InfoStore {
    int getSequence() throws RepositoryException;j
    void updateSequence(int newSeq) throws RepositoryException;
}
