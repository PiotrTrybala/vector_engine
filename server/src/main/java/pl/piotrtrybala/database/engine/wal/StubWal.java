package pl.piotrtrybala.database.engine.wal;

import java.io.IOException;
import java.util.function.Consumer;

public class StubWal implements WAL{
    @Override
    public long append(byte[] payload) throws IOException {
        return 0;
    }

    @Override
    public void recover(long checkpointSequence, Consumer<Entry> applier) throws IOException {

    }

    @Override
    public void checkpoint(long sequence) throws IOException {

    }
}
