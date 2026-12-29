package pl.piotrtrybala.database.engine.executor;

import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.types.Namespace;
import pl.piotrtrybala.database.engine.storage.types.Embedding;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class ExecutorUtils {

    public static byte[] toBytes(String str) {
        return StandardCharsets.UTF_8.encode(str).array();
    }

    public static Namespace selectNamespace(EngineContext context, String namespaceName) throws RepositoryException {
        if (context.getCurrentCollection() == null) {
            try {
                Optional<Namespace> collection = StorageManager.getInstance().getMetadataManager().namespaces().findById(
                        context.getSession().getUser().getId(),
                        namespaceName
                );
                return collection.orElseThrow(() -> new RepositoryException("Could not select namespace"));
            } catch (RepositoryException e) {
                throw new RepositoryException("Could not find this namespace: " + namespaceName);
            }
        }
        return context.getCurrentCollection();
    }

    public static HashMap<String, Object> emptyMetadata() {
        return new HashMap<>();
    }

    public static List<HashMap<String, Object>> selectMetadataFromEmbeddings(List<Embedding> embeddings, List<String> keys, boolean withId) throws ExecutorException {
        List<HashMap<String, Object>> metadataList = new ArrayList<>();
        for (Embedding embedding : embeddings) {
            HashMap<String, Object> metadata = new HashMap<>();
            if (withId) metadata.put("id", embedding.getId());
            HashMap<String, Object> embeddingMetadata = embedding.getMetadata();
            for (String key : keys) {
                metadata.put(key, embeddingMetadata.get(key));
            }
            metadataList.add(metadata);
        }
        return metadataList;
    }

    public static List<HashMap<String, Object>> selectEmbeddingsText(List<Embedding> embeddings) {
        List<HashMap<String, Object>> embeddingsText = new ArrayList<>();
        for (Embedding embedding : embeddings) {
            HashMap<String, Object> embeddingText = new HashMap<>();
            embeddingText.put("id", embedding.getId());
            embeddingText.put("text", new String(embedding.getContent()));
            embeddingsText.add(embeddingText);
        }
        return embeddingsText;
    }
}