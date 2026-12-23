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
//    private final Object resizeLock = new Object();
//    private HnswIndex<Integer, float[], FloatVectorItem, Float> index;
//    private int dimensions;
//
//    public DatabaseEmbeddingIndex() {}
//
//    public DatabaseEmbeddingIndex(int maxElements, int dimensions, int m, int efConstruction) {
//        this.dimensions = dimensions;
//        this.index = HnswIndex.newBuilder(dimensions, DistanceFunctions.FLOAT_COSINE_DISTANCE, maxElements)
//                .withM(m)
//                .withEfConstruction(efConstruction)
//                .build();
//    }
//
//    private DatabaseEmbeddingIndex(HnswIndex<Integer, float[], FloatVectorItem, Float> index, int dimensions) {
//        this.index = index;
//        this.dimensions = dimensions;
//    }
//
//    @Override
//    public void add(int id, float[] vector) {
//        FloatVectorItem item = new FloatVectorItem(id, dimensions, vector);
//
//        synchronized (resizeLock) {
//            if (index.size() >= index.getMaxItemCount()) {
//                int resizedMaxCount = index.getMaxItemCount() * 2;
//                LOGGER.info("resizing index to new size: {}", resizedMaxCount);
//                index.resize(resizedMaxCount);
//            }
//        }
//
//        index.add(item);
//    }
//
//    @Override
//    public void addBatch(Map<Integer, float[]> batch) {
//        for (Map.Entry<Integer, float[]> entry : batch.entrySet()) {
//            add(entry.getKey(), entry.getValue());
//        }
//    }
//
//    @Override
//    public List<IndexSearchResult> search(float[] queryVector, int k) {
//        return index.findNearest(queryVector, k).stream()
//                .map(result -> new IndexSearchResult(
//                        result.item().id(),
//                        result.distance()
//                )).collect(Collectors.toList());
//    }
//
//    @Override
//    public void save(String path) throws IOException {
//        index.save(Path.of(path));
//    }
//
//    public static EmbeddingIndex load(String path, int dimensions) throws IOException {
//        HnswIndex<Integer, float[], FloatVectorItem, Float> index = HnswIndex.load(Path.of(path));
//        return new DatabaseEmbeddingIndex(index, dimensions);
//    }
//
//    public boolean isLoaded() {
//        return this.index != null;
//    }
