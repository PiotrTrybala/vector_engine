package pl.piotrtrybala.database;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.embedder.EmbeddingManager;
import pl.piotrtrybala.database.engine.EngineException;
import pl.piotrtrybala.database.engine.AsyncEngine;
import pl.piotrtrybala.database.executor.WAL;
import pl.piotrtrybala.database.security.AuthenticationManager;
import pl.piotrtrybala.database.storage.ConnectionManager;
import pl.piotrtrybala.database.storage.MetadataSchemaLoader;
import pl.piotrtrybala.database.storage.MetadataStorage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.function.Consumer;

public class Entrypoint {

    private static final Logger LOGGER = LogManager.getLogger(Entrypoint.class.getName());

    private EntrypointConfig config;

    private pl.piotrtrybala.database.engine.Engine engine;
    private WAL wal;

    private static Entrypoint instance;

    private static volatile boolean initialized = false;

    private Entrypoint() {
    }

    public static synchronized void init() throws RuntimeException {
        Entrypoint.init(null);
        Entrypoint.initialized = true;

        EntrypointConfig config = Entrypoint.getInstance().getConfig();

        AuthenticationManager.initialize(config.getAuthConfig());
        MetadataStorage.initialize();
        EmbeddingManager.initialize(config.getEmbedderConfig());

        Runtime.getRuntime().addShutdownHook(new Thread(Entrypoint::shutdown));
    }

    public static synchronized void init(EntrypointConfig config) {
        if (config == null) {
            config = new EntrypointConfig();
        }

        if (instance == null) {
            instance = new Entrypoint();
            instance.config = config;
            instance.engine = new AsyncEngine(config.getEngineConfig());

            MetadataSchemaLoader loader = new MetadataSchemaLoader();
            try {
                loader.load();
            } catch(SQLException | IOException e) {
                throw new RuntimeException(e);
            }

            instance.wal = WAL.open("wal", config.getEngineConfig().getMaxWalSegmentBytes(), entry -> {
                instance.engine.replay(entry.seq(), entry.command());
            });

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

    public WAL getWal() {
        return wal;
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
        if (instance != null) {
            try {
                if (instance.engine != null) {

                }

                if (instance.wal != null) {
                    instance.wal.close();
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to shut down WAL/engine cleanly", e);
            }
        }
        EmbeddingManager.shutdown();
        ConnectionManager.shutdown();
    }

}
