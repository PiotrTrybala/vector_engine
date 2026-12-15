package pl.piotrtrybala.database.embeddings.embedder;

import java.util.HashMap;

public interface EmbeddingsAdapter<T, U> {
    T to(U u);
    U from(T t);
}
