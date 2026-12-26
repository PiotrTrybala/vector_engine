package pl.piotrtrybala.database.engine.embedder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.command.enums.EmbeddingType;
import pl.piotrtrybala.database.engine.storage.index.DatabaseEmbeddingIndex;
import pl.piotrtrybala.database.engine.embedder.types.TestEmbedder;
import pl.piotrtrybala.database.engine.storage.index.EmbeddingIndex;

import java.util.HashMap;
import java.util.Map;

public class EmbeddersManager {

    private static final Logger LOGGER = LogManager.getLogger(EmbeddersManager.class.getName());

    private final Map<EmbeddingType, Embedder> embedders;

    private static EmbeddersManager instance;

    private final EntrypointConfig.EmbedderConfig config;

    private EmbeddersManager(EntrypointConfig.EmbedderConfig config) {
        this.config = config;
        this.embedders = new HashMap<>();
        this.embedders.put(EmbeddingType.TEXT, new TestEmbedder(
                config.getEmbeddingDimensions()
        ));
    }

    public static synchronized void initialize(EntrypointConfig.EmbedderConfig config) {
        if (instance != null) {
            throw new IllegalStateException("EmbedderManager is already initialized");
        }
        instance = new EmbeddersManager(config);
        LOGGER.info("initializing embedders manager...");
    }

    public static synchronized EmbeddersManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("manager should be initialized");
        }
        return instance;
    }

    public Embedder getEmbedder(EmbeddingType type) throws EmbedderException {
        Embedder embedder = this.embedders.get(type);
        if (embedder == null) throw new EmbedderException("embedder for this type is not defined");
        return embedder;
    }
}
