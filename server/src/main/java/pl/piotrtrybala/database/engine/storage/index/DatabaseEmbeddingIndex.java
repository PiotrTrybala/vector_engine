package pl.piotrtrybala.database.engine.storage.index;

import com.github.jelmerk.hnswlib.core.DistanceFunctions;
import com.github.jelmerk.hnswlib.core.Item;
import com.github.jelmerk.hnswlib.core.hnsw.HnswIndex;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DatabaseEmbeddingIndex implements EmbeddingIndex {

    public static class IndexItem implements Item<Integer, float[]> {

        private final int id;
        private final int dimensions;
        private final float[] vector;

        public IndexItem(int id, int dimensions, float[] vector) {
            this.id = id;
            this.dimensions = dimensions;
            this.vector = vector;
        }

        @Override
        public Integer id() {
            return id;
        }

        @Override
        public float[] vector() {
            return vector;
        }

        @Override
        public int dimensions() {
            return dimensions;
        }
    }

    private static final Logger LOGGER = LogManager.getLogger(DatabaseEmbeddingIndex.class);

    private final Object resizeLock = new Object();
    private HnswIndex<Integer, float[], DatabaseEmbeddingIndex.IndexItem, Float> index;
    private final String path;
    private final int dimensions;

    public DatabaseEmbeddingIndex(String path) {
        try {
            this.path = path;
            this.index = HnswIndex.load(Path.of(path));
            this.dimensions = this.index.getDimensions();
        } catch (IOException e) {
            LOGGER.error("failed to load index: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public DatabaseEmbeddingIndex(String path, int dimensions, int maxElements, int m, int efConstruction) {
        this.path = path;
        this.dimensions = dimensions;
        this.index = HnswIndex.newBuilder(dimensions, DistanceFunctions.FLOAT_COSINE_DISTANCE, maxElements)
                .withM(m)
                .withEfConstruction(efConstruction)
                .build();
    }

    public DatabaseEmbeddingIndex(String path, int dimensions, HnswIndex<Integer, float[], DatabaseEmbeddingIndex.IndexItem, Float> index) {
        this.path = path;
        this.dimensions = dimensions;
        this.index = index;
    }

    @Override
    public void add(int id, float[] vector) {
        IndexItem indexItem = new IndexItem(id, dimensions, vector);
        synchronized (resizeLock) {
            if (index.size() >= index.getMaxItemCount()) {
                int resizedCount = index.getMaxItemCount() * 2;
                index.resize(resizedCount);
            }
        }

        index.add(indexItem);
    }

    @Override
    public void remove(int id) {
        throw new RuntimeException("not implemented");
    }

    @Override
    public List<SearchResult> search(float[] query, int k) {

        return index.findNearest(query, k).stream()
                .map(result -> new SearchResult(
                        result.item().id(),
                        result.distance()
                )).collect(Collectors.toList());
    }

    @Override
    public void save() throws IOException {
        index.save(Path.of(path));
    }

    @Override
    public EmbeddingIndex load(String path) throws IOException {
        HnswIndex<Integer, float[], IndexItem, Float> index = HnswIndex.load(Path.of(path));
        return new DatabaseEmbeddingIndex(path, dimensions, index);
    }
}
