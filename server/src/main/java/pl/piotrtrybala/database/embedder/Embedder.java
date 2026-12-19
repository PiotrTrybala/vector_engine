package pl.piotrtrybala.database.embedder;

public interface Embedder {
    float[] create(byte[] data);
}
