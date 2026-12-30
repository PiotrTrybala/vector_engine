package pl.piotrtrybala.database.engine.wal;

public class WalManager {

    private static WalManager instance;
    private WAL wal;

    private WalManager() {}

    public static void init() {
        if (instance != null) {
            throw new IllegalStateException("WalManager is already initialized");
        }
        instance = new WalManager();
    }

    public static WalManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("WalManager is not initialized");
        }
        return instance;
    }


}
