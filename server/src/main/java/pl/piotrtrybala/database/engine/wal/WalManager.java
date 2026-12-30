package pl.piotrtrybala.database.engine.wal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;

import java.io.IOException;

public class WalManager {

    private static final Logger LOGGER = LogManager.getLogger(WalManager.class);

    private static WalManager instance;
    private final WAL wal;

    private WalManager(EntrypointConfig.EngineConfig config) {
        if (config.getJournalMode() == EntrypointConfig.JournalMode.NONE) {
            this.wal = new StubWal();
        } else {
            try {
                this.wal = FileWal.open(config.getMaxWalSegmentBytes());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void initialize(EntrypointConfig.EngineConfig config) {

        if (config.getJournalMode() == EntrypointConfig.JournalMode.NONE) {
            LOGGER.info("wal is not initialized, journal mode = {}", config.getJournalMode().getMode());
            return;
        }

        if (instance != null) {
            throw new IllegalStateException("WalManager is already initialized");
        }
        instance = new WalManager(config);
    }

    public static WalManager getInstance() {

        if (instance == null) {
            throw new IllegalStateException("WalManager is not initialized");
        }
        return instance;
    }

    public WAL wal() {
        return this.wal;
    }
}
