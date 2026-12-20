package pl.piotrtrybala.database.engine.executor.async.results;

import pl.piotrtrybala.database.command.enums.SelectType;
import pl.piotrtrybala.database.command.types.SelectCommand;
import pl.piotrtrybala.database.engine.executor.ExecutorException;
import pl.piotrtrybala.database.engine.executor.ExecutorUtils;
import pl.piotrtrybala.database.engine.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.base.*;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectResult extends BaseResult implements AsyncResult {

    private List<Embedding> embeddings;
    private SelectCommand command;
    private SelectType type;

    public SelectResult(SelectType type, SelectCommand command, List<Embedding> embeddings) {
        super(Source.QUERY);
        this.type = type;
        this.embeddings = embeddings;
        this.command = command;
    }

    @Override
    public char[] getResult() {
        switch (type) {
            case METADATA -> {

                List<String> metadataKeys = command.getMetadata();
                List<HashMap<String, Object>> metadataList = new ArrayList<>();
                try {
                    metadataList = ExecutorUtils.selectMetadataFromEmbeddings(
                            embeddings,
                            metadataKeys,
                            true
                    );
                } catch (ExecutorException e) {
                    return new ErrorResult(Source.QUERY, Status.NO_DATA, Error.EMBEDDINGS_NOT_FOUND).getResult();
                }

                return ResultBuilder.newBuilder()
                        .status(status)
                        .error(error)
                        .data(new HashMap<>(Map.of(
                                "embeddings", metadataList
                        )))
                        .build()
                        .toCharArray();
            }
            case TEXT -> {
                List<HashMap<String, Object>> embeddingsTextList = ExecutorUtils.selectEmbeddingsText(embeddings);
                for (Embedding embedding : embeddings) {
                    HashMap<String, Object> embeddingsText = new HashMap<>();
                    embeddingsText.put("id", embedding.getId());
                    embeddingsText.put("text", new String(embedding.getContent()));
                    embeddingsTextList.add(embeddingsText);
                }
                return ResultBuilder.newBuilder()
                        .status(status)
                        .error(error)
                        .data(new HashMap<>(Map.of(
                                "embeddings", embeddingsTextList
                        )))
                        .build()
                        .toCharArray();
            }
            case IMAGE -> {
                ErrorResult result = new ErrorResult(Source.QUERY, Status.NOT_IMPLEMENTED, Error.NOT_IMPLEMENTED);
                return result.getResult();
            }
            case ALL -> {
                List<HashMap<String, Object>> embeddingsList = new ArrayList<>();
                for (Embedding embedding : embeddings) {
                    HashMap<String, Object> embeddingsMetadata = new HashMap<>();
                    embeddingsMetadata.put("id", embedding.getId());
                    embeddingsMetadata.put("content", embedding.getContent());
                    embeddingsMetadata.put("metadata", embedding.getMetadata());
                    embeddingsList.add(embeddingsMetadata);
                }

                return ResultBuilder.newBuilder()
                        .status(status)
                        .error(error)
                        .data(new HashMap<>(Map.of(
                                "embeddings", embeddingsList
                        )))
                        .build()
                        .toCharArray();
            }
            default -> {
                return new char[0];
            }
        }
    }
}
