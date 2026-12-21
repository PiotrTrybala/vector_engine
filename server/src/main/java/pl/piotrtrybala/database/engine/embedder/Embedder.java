package pl.piotrtrybala.database.engine.embedder;

public interface Embedder {
    float[] create(byte[] data);
}
