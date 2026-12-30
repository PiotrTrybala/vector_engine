package pl.piotrtrybala.database.engine.wal;

import pl.piotrtrybala.database.command.Command;

import java.io.IOException;
import java.util.function.Consumer;

public interface WAL {

    record Entry(long sequence, byte[] payload) {}

    long append(byte[] payload) throws IOException;
    void recover(long checkpointSequence, Consumer<Entry> applier) throws IOException;
    void checkpoint(long sequence) throws IOException;

}
