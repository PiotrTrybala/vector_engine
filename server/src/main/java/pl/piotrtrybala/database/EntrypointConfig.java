package pl.piotrtrybala.database;

import com.moandjiezana.toml.Toml;

import java.io.File;

public class EntrypointConfig {

    public static final String DEFAULT_ROOT_PASSWORD = "root";
    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin";

    public static class AuthConfig {
        private String username;
        private String password;
        private String rootPassword;
        public AuthConfig() {
            this.username = DEFAULT_USERNAME;
            this.password = DEFAULT_PASSWORD;
            this.rootPassword = DEFAULT_ROOT_PASSWORD;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRootPassword() {
            return rootPassword;
        }

        public void setRootPassword(String rootPassword) {
            this.rootPassword = rootPassword;
        }
    }

    public static final int DEFAULT_PORT = 15575;
    public static final int DEFAULT_IDLE_TIMEOUT = 10000;
    public static final int DEFAULT_MAX_COMMAND_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_WORKER_POOL_SIZE = 10;

    public static class EngineConfig {

        private int port;
        private int idleTimeout;
        private int maxCommandBufferSize;
        private int workers;

        public EngineConfig() {
            this.port = DEFAULT_PORT;
            this.idleTimeout = DEFAULT_IDLE_TIMEOUT;
            this.maxCommandBufferSize = DEFAULT_MAX_COMMAND_BUFFER_SIZE;
            this.workers = DEFAULT_WORKER_POOL_SIZE;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public int getIdleTimeout() {
            return idleTimeout;
        }

        public void setIdleTimeout(int idleTimeout) {
            this.idleTimeout = idleTimeout;
        }

        public int getMaxCommandBufferSize() {
            return maxCommandBufferSize;
        }

        public void setMaxCommandBufferSize(int maxCommandBufferSize) {
            this.maxCommandBufferSize = maxCommandBufferSize;
        }

        public int getWorkers() {
            return workers;
        }

        public void setWorkers(int workers) {
            this.workers = workers;
        }
    }

    public static final boolean DEFAULT_SNAPSHOT = false;
    public static final int DEFAULT_INDEX_SNAPSHOT_INTERVAL = 3600; // sec
    public static final int DEFAULT_DB_SNAPSHOT_INTERVAL = 3600;
    public static final String DEFAULT_SNAPSHOT_DIR = "./snapshots";

    public static class SnapshotConfig {
        private boolean snapshot;
        private int indexSnapshotInterval;
        private int dbSnapshotInterval;
        private String snapshotDir;

        public SnapshotConfig() {
            this.snapshot = DEFAULT_SNAPSHOT;
            this.indexSnapshotInterval = DEFAULT_INDEX_SNAPSHOT_INTERVAL;
            this.dbSnapshotInterval = DEFAULT_DB_SNAPSHOT_INTERVAL;
            this.snapshotDir = DEFAULT_SNAPSHOT_DIR;
        }

        public boolean isSnapshot() {
            return snapshot;
        }

        public void setSnapshot(boolean snapshot) {
            this.snapshot = snapshot;
        }

        public int getIndexSnapshotInterval() {
            return indexSnapshotInterval;
        }

        public void setIndexSnapshotInterval(int indexSnapshotInterval) {
            this.indexSnapshotInterval = indexSnapshotInterval;
        }

        public int getDbSnapshotInterval() {
            return dbSnapshotInterval;
        }

        public void setDbSnapshotInterval(int dbSnapshotInterval) {
            this.dbSnapshotInterval = dbSnapshotInterval;
        }

        public String getSnapshotDir() {
            return snapshotDir;
        }

        public void setSnapshotDir(String snapshotDir) {
            this.snapshotDir = snapshotDir;
        }

        public SnapshotConfig(boolean snapshot, int indexSnapshotInterval, int dbSnapshotInterval) {
            this.snapshot = snapshot;
            this.indexSnapshotInterval = indexSnapshotInterval;
            this.dbSnapshotInterval = dbSnapshotInterval;
        }
    }

    public static final int DEFAULT_EMBEDDING_DIMENSIONS = 4; // dev config
    public static final int DEFAULT_MAX_WRITE_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_CHUNK_BUFFER_SIZE = 4096;
    public static final int DEFAULT_MAX_INDEX_ELEMENT_COUNT = 10000;
    public static final String DEFAULT_EMBEDDINGS_INDEX_PATH = "./emb.data";

    // buffer
    public static class EmbedderConfig {

        private int embeddingDimensions;
        private int maxWriteBufferSize;
        private int maxChunkBufferSize;
        private final int maxIndexElementCount;
        private final String embeddingsIndexPath;

        public EmbedderConfig() {
            this.embeddingDimensions = DEFAULT_EMBEDDING_DIMENSIONS;
            this.maxWriteBufferSize = DEFAULT_MAX_WRITE_BUFFER_SIZE;
            this.maxChunkBufferSize = DEFAULT_CHUNK_BUFFER_SIZE;
            this.maxIndexElementCount = DEFAULT_MAX_INDEX_ELEMENT_COUNT;
            this.embeddingsIndexPath = DEFAULT_EMBEDDINGS_INDEX_PATH;
        }

        public int getEmbeddingDimensions() {
            return embeddingDimensions;
        }

        public void setEmbeddingDimensions(int embeddingDimensions) {
            this.embeddingDimensions = embeddingDimensions;
        }

        public int getMaxWriteBufferSize() {
            return maxWriteBufferSize;
        }

        public void setMaxWriteBufferSize(int maxWriteBufferSize) {
            this.maxWriteBufferSize = maxWriteBufferSize;
        }

        public int getMaxChunkBufferSize() {
            return maxChunkBufferSize;
        }

        public void setMaxChunkBufferSize(int maxChunkBufferSize) {
            this.maxChunkBufferSize = maxChunkBufferSize;
        }

        public int getMaxIndexElementCount() {
            return maxIndexElementCount;
        }

        public String getEmbeddingsIndexPath() {
            return embeddingsIndexPath;
        }
    }

    private final AuthConfig authConfig;
    private final EngineConfig engineConfig;
    private final SnapshotConfig snapshotConfig;
    private final EmbedderConfig embedderConfig;

    public EntrypointConfig() {
        this.authConfig = new AuthConfig();
        this.engineConfig = new EngineConfig();
        this.snapshotConfig = new SnapshotConfig();
        this.embedderConfig = new EmbedderConfig();
    }

    private static class Engine {
        public int port;
        public int idleTimeout;
        public int maxCommandBufferSize;
        public int workers;
    }

    private static class Snapshot {
        public boolean snapshot;
        public int indexSnapshotInterval;
        public int dbSnapshotInterval;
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
            Engine engine = toml.getTable("engine").to(Engine.class);
            Snapshot snapshot = toml.getTable("snapshot").to(Snapshot.class);
            Auth auth = toml.getTable("auth").to(Auth.class);
            Embedder embedder = toml.getTable("embedder").to(Embedder.class);

            this.engineConfig = new EngineConfig();
            this.engineConfig.setPort(engine.port);
            this.engineConfig.setIdleTimeout(engine.idleTimeout);
            this.engineConfig.setMaxCommandBufferSize(engine.maxCommandBufferSize);
            this.engineConfig.setWorkers(engine.workers);

            this.snapshotConfig = new SnapshotConfig();
            this.snapshotConfig.setSnapshot(snapshot.snapshot);
            this.snapshotConfig.setIndexSnapshotInterval(snapshot.indexSnapshotInterval);
            this.snapshotConfig.setDbSnapshotInterval(snapshot.dbSnapshotInterval);

            this.authConfig = new AuthConfig();
            this.authConfig.setUsername(auth.username);
            this.authConfig.setPassword(auth.password);
            this.authConfig.setRootPassword(auth.rootPassword);

            this.embedderConfig = new EmbedderConfig();
            this.embedderConfig.setEmbeddingDimensions(embedder.embeddingDimensions);
            this.embedderConfig.setMaxChunkBufferSize(embedder.maxChunkBufferSize);
            this.embedderConfig.setMaxWriteBufferSize(embedder.maxWriteBufferSize);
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
