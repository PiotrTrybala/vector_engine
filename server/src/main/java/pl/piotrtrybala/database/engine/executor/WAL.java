package pl.piotrtrybala.database.engine.executor;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.CRC32C;

import static java.nio.file.StandardOpenOption.*;

public class WAL implements AutoCloseable {

    public record Entry(long seq, CommandType type, Command command) {
    }

    private static final int HEADER_BYTES = 16;
    private static final int MAX_COMMAND_BYTES = 64 << 20;
    private static final int QUEUE_CAPACITY = 10_000;

    private Path dir;

    private final ReentrantLock lock = new ReentrantLock();
    private final ArrayDeque<Entry> queue = new ArrayDeque<>();

    private FileChannel channel;
    private Thread writer;

    private WAL() {

    }

    @Override
    public void close() throws Exception {

    }
}
