package pl.piotrtrybala.database.engine.storage.index;

import java.io.IOException;

public interface EmbeddingLoader {

    void load(EmbeddingIndex index, String path, int dimensions, int totalVectors) throws IOException;

}
