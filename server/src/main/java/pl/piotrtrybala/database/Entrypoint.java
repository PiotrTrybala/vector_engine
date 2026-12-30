package pl.piotrtrybala.database;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.engine.Engine;
import pl.piotrtrybala.database.engine.embedder.EmbeddersManager;
import pl.piotrtrybala.database.engine.EngineException;
import pl.piotrtrybala.database.engine.DatabaseEngine;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.wal.WAL;
import pl.piotrtrybala.database.engine.security.AuthenticationManager;
import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.StorageManager;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLInfoStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.InfoStore;
import pl.piotrtrybala.database.engine.wal.WalManager;

import java.io.IOException;

public class Entrypoint {

    private static final Logger LOGGER = LogManager.getLogger(Entrypoint.class.getName());

    private EntrypointConfig config;
    private Engine engine;
    private InfoStore infoStore;

    private static Entrypoint instance;

    private static volatile boolean initialized = false;

    private Entrypoint() {
    }

    public static synchronized void init() throws RuntimeException {
        LOGGER.info("initializing entrypoint...");
        Entrypoint.init(EntrypointConfig.DEFAULT_CONFIG_PATH);
        Entrypoint.initialized = true;

        EntrypointConfig config = Entrypoint.getInstance().getConfig();

        WalManager.initialize(config.getEngineConfig());

        StorageManager.init(config.getEmbedderConfig());
        EmbeddersManager.initialize(config.getEmbedderConfig());
        AuthenticationManager.initialize(config.getAuthConfig());

        Runtime.getRuntime().addShutdownHook(new Thread(Entrypoint::shutdown));
    }

    public static synchronized void init(String path) {
        if (instance == null) {
            instance = new Entrypoint();
            instance.config = new EntrypointConfig(path);

            instance.infoStore = new SQLInfoStore();
            instance.engine = new DatabaseEngine(instance.config.getEngineConfig(), instance.infoStore);

            try {
                instance.engine.init();
            } catch (EngineException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static synchronized Entrypoint getInstance() {
        if (instance == null) {
            throw new RuntimeException("failed to initialize application");
        }
        return instance;
    }

    public EntrypointConfig getConfig() {
        return config;
    }

    public void run() {
        if (!initialized) {
            throw new RuntimeException("Entrypoint is not initialized");
        }
        LOGGER.info("running engine...");
        try {
            engine.run();
        } catch (EngineException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public static synchronized void shutdown() throws RuntimeException {

        try {
            long sequence = instance.infoStore.getSequence();
            WalManager.getInstance().wal().checkpoint(sequence);
        } catch (RepositoryException e) {
            LOGGER.error("failed to retrieve sequence: {}", e.getMessage());
        } catch (IOException e) {
            LOGGER.error("failed to create checkpoint: {}", e.getMessage());
        }

        StorageManager.shutdown();
        ConnectionManager.shutdown();
    }

}
