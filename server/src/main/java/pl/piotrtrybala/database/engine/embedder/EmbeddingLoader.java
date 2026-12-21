package pl.piotrtrybala.database.engine.embedder;

import java.io.IOException;

public interface EmbeddingLoader {

    void load(EmbeddingIndex index, String path, int dimensions, int totalVectors) throws IOException;

}
