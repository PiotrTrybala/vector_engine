package pl.piotrtrybala.database;

public class EntrypointConfig {

    public static final String DEFAULT_ROOT_PASSWORD = "root";
    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin";

    // auth
    public record AuthConfig(String username, String password, String rootPassword) {
        public AuthConfig() {
            this(DEFAULT_USERNAME, DEFAULT_PASSWORD, DEFAULT_ROOT_PASSWORD);
        }

    }

    public static final int DEFAULT_PORT = 15575;
    public static final int DEFAULT_IDLE_TIMEOUT = 10000;
    public static final int DEFAULT_MAX_QUERY_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_PROCESSING_WORKER_POOL_SIZE = 10;

    // engine parameters
    public record EngineConfig(int port, int idleTimeout, int maxQueryBufferSize, int processingWorkerPoolSize) {
        public EngineConfig() {
            this(DEFAULT_PORT, DEFAULT_IDLE_TIMEOUT, DEFAULT_MAX_QUERY_BUFFER_SIZE, DEFAULT_PROCESSING_WORKER_POOL_SIZE);
        }

    }

    public static final int DEFAULT_EMBEDDING_SIZE = 4; // dev config
    public static final int DEFAULT_MAX_WRITE_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_MAX_INDEX_ELEMENT_COUNT = 10000;
    public static final String DEFAULT_EMBEDDINGS_INDEX_PATH = "./emb.data";

    // buffer
    public record EmbedderConfig(int embeddingSize,
                                 int maxWriteBufferSize,
                                 int maxIndexElementCount,
                                 String embeddingsIndexPath) {
        public EmbedderConfig() {
            this(DEFAULT_EMBEDDING_SIZE,
                    DEFAULT_MAX_WRITE_BUFFER_SIZE,
                    DEFAULT_MAX_INDEX_ELEMENT_COUNT,
                    DEFAULT_EMBEDDINGS_INDEX_PATH);
        }
    }

    private final AuthConfig authConfig;
    private final EngineConfig engineConfig;
    private final EmbedderConfig embedderConfig;

    public EntrypointConfig() {
        this.authConfig = new AuthConfig();
        this.engineConfig = new EngineConfig();
        this.embedderConfig = new EmbedderConfig();
    }

    private static final int MAX_EMBEDDING_INDEX_SIZE = 10000;

    public EntrypointConfig(String path) {
        this.authConfig = new AuthConfig();
        this.engineConfig = new EngineConfig();
        this.embedderConfig = new EmbedderConfig();
    }
    public AuthConfig getAuthConfig() {
        return authConfig;
    }

    public EngineConfig getEngineConfig() {
        return engineConfig;
    }

    public EmbedderConfig getEmbedderConfig() {
        return embedderConfig;
    }
}
