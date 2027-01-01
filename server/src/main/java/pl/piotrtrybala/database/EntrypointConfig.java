package pl.piotrtrybala.database;

import com.moandjiezana.toml.Toml;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.nio.file.Path;

public class EntrypointConfig {

    private static final Logger LOGGER = LogManager.getLogger(EntrypointConfig.class);

    public static final String DEFAULT_CONFIG_PATH = "../db.toml";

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

    public static enum JournalMode {
        NONE("none"),
        WAL("wal"),;

        public static JournalMode from(String raw) {
            String value = raw.trim().toLowerCase();
            if (value.equals("none")) return JournalMode.NONE;
            if (value.equals("wal")) return JournalMode.WAL;
            throw new IllegalArgumentException("invalid value for journal mode: " + value);
        }

        private final String mode;

        JournalMode(String mode) {
            this.mode = mode;
        }

        public String getMode() {
            return mode;
        }
    }

    public static final int DEFAULT_PORT = 15575;
    public static final int DEFAULT_IDLE_TIMEOUT = 10000;
    public static final int DEFAULT_MAX_COMMAND_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_MAX_WAL_SEGMENT_BYTES = 64 << 20;
    public static final int DEFAULT_WORKER_POOL_SIZE = 10;
    public static final JournalMode DEFAULT_JOURNAL_MODE = JournalMode.WAL;

    public static class EngineConfig {

        private int port;
        private int idleTimeout;
        private int maxCommandBufferSize;
        private int maxWalSegmentBytes;
        private int workers;
        private JournalMode journalMode;

        public EngineConfig() {
            this.port = DEFAULT_PORT;
            this.idleTimeout = DEFAULT_IDLE_TIMEOUT;
            this.maxCommandBufferSize = DEFAULT_MAX_COMMAND_BUFFER_SIZE;
            this.maxWalSegmentBytes = DEFAULT_MAX_WAL_SEGMENT_BYTES;
            this.workers = DEFAULT_WORKER_POOL_SIZE;
            this.journalMode = DEFAULT_JOURNAL_MODE;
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

        public int getMaxWalSegmentBytes() {
            return maxWalSegmentBytes;
        }

        public void setMaxWalSegmentBytes(int maxWalSegmentBytes) {
            this.maxWalSegmentBytes = maxWalSegmentBytes;
        }

        public JournalMode getJournalMode() {
            return journalMode;
        }

        public void setJournalMode(JournalMode journalMode) {
            this.journalMode = journalMode;
        }
    }

    public enum TlsVersion {
        TLS12("TLSv1.2");

        private final String version;

        TlsVersion(String version) {
            this.version = version;
        }

        @Override
        public String toString() {
            return version;
        }

        public static TlsVersion from(String raw) {
            String value = raw.trim().toLowerCase();
            if (value.equals("tlsv1.2")) return TlsVersion.TLS12;
            throw new IllegalArgumentException("unknown tls version: " + raw);
        }
    }

    public static boolean DEFAULT_ENABLE_TLS = false;
    public static TlsVersion DEFAULT_TLS_VERSION = TlsVersion.TLS12;
    public static String DEFAULT_KEYSTORE_PATH = "/keystore.p12";

    public static class TLSConfig {
        private boolean enableTls;
        private TlsVersion tlsVersion;
        private String keystorePath;

        public TLSConfig() {
            this.enableTls = DEFAULT_ENABLE_TLS;
            this.tlsVersion = DEFAULT_TLS_VERSION;
            this.keystorePath = DEFAULT_KEYSTORE_PATH;
        }

        public TLSConfig(boolean enableTls, TlsVersion tlsVersion, String keystorePath) {
            this.enableTls = enableTls;
            this.tlsVersion = tlsVersion;
            this.keystorePath = keystorePath;
        }

        public boolean isEnableTls() {
            return enableTls;
        }

        public void setEnableTls(boolean enableTls) {
            this.enableTls = enableTls;
        }

        public TlsVersion getTlsVersion() {
            return tlsVersion;
        }

        public void setTlsVersion(TlsVersion tlsVersion) {
            this.tlsVersion = tlsVersion;
        }

        public String getKeystorePath() {
            return keystorePath;
        }

        public void setKeystorePath(String keystorePath) {
            this.keystorePath = keystorePath;
        }
    }

    public static final int DEFAULT_EMBEDDING_DIMENSIONS = 4; // dev config
    public static final int DEFAULT_MAX_WRITE_BUFFER_SIZE = Short.MAX_VALUE;
    public static final int DEFAULT_CHUNK_BUFFER_SIZE = 4096;
    public static final int DEFAULT_MAX_INDEX_ELEMENT_COUNT = 10000;
    public static final String DEFAULT_EMBEDDINGS_INDEX_PATH = "./emb.data";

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
    private final EmbedderConfig embedderConfig;
    private final TLSConfig tlsConfig;

    public EntrypointConfig() {
        this.authConfig = new AuthConfig();
        this.engineConfig = new EngineConfig();
        this.embedderConfig = new EmbedderConfig();
        this.tlsConfig = new TLSConfig();
    }

    private static class Engine {
        public int port;
        public int idleTimeout;
        public int maxCommandBufferSize;
        public int maxWalSegmentBytes;
        public int workers;
        public String journalMode;
    }

    private static class Snapshot {
        public boolean snapshot;
        public int indexSnapshotInterval;
        public int dbSnapshotInterval;
    }

    private static class Tls {
        public boolean enableTls;
        public String tlsVersion;
        public String keystorePath;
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
        LOGGER.info("loading config from {}, {}", path, file.getAbsolutePath());
        if (file.isDirectory() || !file.exists()) {
            LOGGER.info("config file not found, loading default");
            this.engineConfig = new EngineConfig();
            this.authConfig = new AuthConfig();
            this.embedderConfig = new EmbedderConfig();
            this.tlsConfig = new TLSConfig();
            return;
        }
        Toml toml = new Toml().read(file);

        try {
            Engine engine = toml.getTable("engine").to(Engine.class);
            Tls tls = toml.getTable("tls").to(Tls.class);
            Auth auth = toml.getTable("auth").to(Auth.class);
            Embedder embedder = toml.getTable("embedder").to(Embedder.class);

            this.engineConfig = new EngineConfig();
            this.engineConfig.setPort(engine.port);
            this.engineConfig.setIdleTimeout(engine.idleTimeout);
            this.engineConfig.setMaxCommandBufferSize(engine.maxCommandBufferSize);
            this.engineConfig.setMaxWalSegmentBytes(engine.maxWalSegmentBytes);
            this.engineConfig.setWorkers(engine.workers);
            this.engineConfig.setJournalMode(JournalMode.valueOf(engine.journalMode));

            this.tlsConfig = new TLSConfig();
            this.tlsConfig.setEnableTls(tls.enableTls);
            this.tlsConfig.setTlsVersion(TlsVersion.from(tls.tlsVersion));
            this.tlsConfig.setKeystorePath(tls.keystorePath);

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

    public TLSConfig getTlsConfig() {
        return tlsConfig;
    }

    public EngineConfig getEngineConfig() {
        return engineConfig;
    }

    public EmbedderConfig getEmbedderConfig() {
        return embedderConfig;
    }
}
