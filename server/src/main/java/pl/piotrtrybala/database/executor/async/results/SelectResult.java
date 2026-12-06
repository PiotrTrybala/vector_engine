package pl.piotrtrybala.database.executor.async.results;

import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;
import pl.piotrtrybala.database.executor.async.results.base.Status;
import pl.piotrtrybala.database.storage.types.Embedding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectResult extends BaseResult implements AsyncResult {

    private final List<HashMap<String, Object>> embeddingMetadata;
    private final List<Embedding> embeddings;

    public SelectResult(List<HashMap<String, Object>> embeddingMetadata, List<Embedding> embeddings) {
        super(Source.QUERY);
        this.embeddingMetadata = embeddingMetadata;
        this.embeddings = embeddings;
    }

    @Override
    public char[] getResult() {

        if (embeddingMetadata != null) {
            return ResultBuilder.newBuilder()
                    .status(status)
                    .error(error)
                    .data(new HashMap<>(Map.of(
                            "embeddings", embeddingMetadata
                    )))
                    .build()
                    .toCharArray();
        }

        if (embeddings != null) {
            List<HashMap<String, Object>> response = new ArrayList<>();
            for (Embedding embedding : embeddings) {
                HashMap<String, Object> emb = new HashMap<>();
                emb.put("id", embedding.getId());
                emb.put("text", new String(embedding.getContent()));
                response.add(emb);
            }
            return ResultBuilder.newBuilder()
                    .status(status)
                    .error(error)
                    .data(new HashMap<>(Map.of(
                            "embeddings", response
                    )))
                    .build()
                    .toCharArray();
        }



        return ResultBuilder.newBuilder()
                .status(Status.OK)
                .data(new HashMap<>(Map.of(
                        "embeddings", List.of()
                )))
                .build()
                .toCharArray();
    }
}
