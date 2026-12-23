package pl.piotrtrybala.database.engine.storage.index;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface EmbeddingIndex {

    record SearchResult(int id, float score) {}

    void add(int id, float[] vector);
    void remove(int id);

    List<SearchResult> search(float[] query, int k);

    void save() throws IOException;
    EmbeddingIndex load(String path) throws IOException;
}