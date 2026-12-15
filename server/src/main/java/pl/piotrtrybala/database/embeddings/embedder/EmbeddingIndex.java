package pl.piotrtrybala.database.embeddings.embedder;

import com.github.jelmerk.hnswlib.core.hnsw.HnswIndex;
import pl.piotrtrybala.database.embeddings.embedder.impl.EmbeddingIndexImpl;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public interface EmbeddingIndex {
    void add(int id, float[] vector);
    void addBatch(Map<Integer, float[]> batch);
    List<IndexSearchResult> search(float[] queryVector, int k);

    void save(String path) throws IOException;
    record IndexSearchResult(int id, float score) { }
}
