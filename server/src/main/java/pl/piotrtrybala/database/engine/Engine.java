package pl.piotrtrybala.database.engine;

import pl.piotrtrybala.database.engine.EngineException;

public interface Engine {
    void init() throws EngineException;
    void run() throws EngineException;

    void replay(long seq, byte[] command);
}
