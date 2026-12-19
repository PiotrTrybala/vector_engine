package pl.piotrtrybala.database.executor;

import pl.piotrtrybala.database.command.enums.CommandType;

public class WAL implements AutoCloseable {

    public record Entry(long seq, byte[] command) {}


    @Override
    public void close() throws Exception {

    }
}
