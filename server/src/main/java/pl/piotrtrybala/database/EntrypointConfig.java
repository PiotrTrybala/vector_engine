package pl.piotrtrybala.database;

import com.moandjiezana.toml.Toml;

import java.io.File;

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
    public static final int DEFAULT_MAX_COMMAND_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_PROCESSING_WORKER_POOL_SIZE = 10;

    // engine parameters
    public record EngineConfig(int port, int idleTimeout, int maxCommandBufferSize, int processingWorkerPoolSize) {
        public EngineConfig() {
            this(DEFAULT_PORT, DEFAULT_IDLE_TIMEOUT, DEFAULT_MAX_COMMAND_BUFFER_SIZE, DEFAULT_PROCESSING_WORKER_POOL_SIZE);
        }

    }

    public static final int DEFAULT_EMBEDDING_DIMENSIONS = 4; // dev config
    public static final int DEFAULT_MAX_WRITE_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_MAX_INDEX_ELEMENT_COUNT = 10000;
    public static final String DEFAULT_EMBEDDINGS_INDEX_PATH = "./emb.data";

    // buffer
    public record EmbedderConfig(int embeddingDimensions,
                                 int maxWriteBufferSize,
                                 int maxIndexElementCount,
                                 String embeddingsIndexPath) {
        public EmbedderConfig() {
            this(DEFAULT_EMBEDDING_DIMENSIONS,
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

    private static class General {
        public int port;
        public int idleTimeout;
        public int maxCommandBufferSize;
        public int workers;
    }

    private static class Auth {
        public String rootPassword;
        public String username;
        public String password;
    }

    private static class Embedder {
        public int embeddingDimensions;
        public int maxWriteBufferSize;
        public int maxChunkBufferSize;
    }

    public EntrypointConfig(String path) {
        File file = new File(path);
        Toml toml = new Toml().read(file);

        try {
            General general = toml.getTable("general").to(General.class);
            Auth auth = toml.getTable("auth").to(Auth.class);
            Embedder embedder = toml.getTable("embedder").to(Embedder.class);

            this.authConfig = new AuthConfig(
                    auth.username,
                    auth.password,
                    auth.rootPassword
            );

            this.engineConfig = new EngineConfig(
                    general.port,
                    general.idleTimeout,
                    general.maxCommandBufferSize,
                    general.workers
            );
            this.embedderConfig = new EmbedderConfig(
                    embedder.embeddingDimensions,
                    embedder.maxWriteBufferSize,
                    embedder.maxChunkBufferSize,
                    "./emb.data"
            );
        } catch (NullPointerException e) {
            throw new RuntimeException("failed to initialize config");
        }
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
