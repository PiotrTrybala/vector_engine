package pl.piotrtrybala.database.engine.executor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.FileNameMap;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.zip.CRC32C;

import static java.nio.file.StandardOpenOption.*;

public class WAL implements AutoCloseable {

    private static final Logger LOGGER = LogManager.getLogger(WAL.class);

    public record Entry(long sequence, Command command) {}

    private static final int HEADER = 16;
    private static final int MAX_PAYLOAD = 64 << 20;

    private final Path dir;
    private final long segmentBytes;
    private final TreeMap<Long, Path> segments = new TreeMap<>();

    private FileChannel lockChannel;
    private FileChannel channel;
    private long nextSequence;
    private boolean failed, closed;

    public static final Path DEFAULT_WAL_PATH = Path.of("wal");

    private WAL(Path dir, long segmentBytes) {
        this.dir = dir;
        this.segmentBytes = segmentBytes;
    }

    public static WAL open(Path dir, long segmentBytes) throws IOException {
        WAL wal = new WAL(dir, segmentBytes);
        Files.createDirectories(wal.dir);
        if (wal.dir.getParent() != null) sync(wal.dir.getParent());
        wal.lockChannel = FileChannel.open(wal.dir.resolve("LOCK"), CREATE, WRITE);
        boolean locked = false;
        try {
            locked = wal.lockChannel.tryLock() != null;
        } catch(OverlappingFileLockException ignored) {
        } finally {
            if (!locked) wal.lockChannel.close();
        }
        return wal;
    }

    public synchronized void recover(long checkpointSequence, Consumer<Entry> replay) throws IOException {
        if (closed || channel != null || failed) throw new IllegalStateException("cannot recover");
        failed = true;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.wal")) {
            for (Path p : files) {
                String name = p.getFileName().toString();
                segments.put(Long.parseLong(name.substring(0, name.length() - 4)), p);
            }
        }
        if (segments.isEmpty()) {
            nextSequence = checkpointSequence + 1;
            startSegment();
        } else {
            nextSequence = segments.firstKey();
            if (nextSequence > checkpointSequence + 1) throw new IOException("log entries are missing");
            for (var segment : segments.entrySet()) {
                if (segment.getKey() != nextSequence) throw new IOException("found gap before " + segment.getValue());
                boolean last = segment.getKey().equals(segments.lastKey());
                readSegment(segment.getValue(), last, checkpointSequence, replay);
            }
            if (nextSequence <= checkpointSequence) throw new IOException("Log ends before checkpoint");
            channel = FileChannel.open(segments.lastEntry().getValue(), WRITE, APPEND);
        }
        failed = false;
    }

    public synchronized long append(Command command) throws IOException {
        if (closed || failed || channel == null) throw new IllegalStateException("wal is not writable");
        byte[] payload = command.serialize();
        if (payload.length > MAX_PAYLOAD) throw new IllegalStateException("command payload is too large");
        try {
            if (channel.size() > 0 && channel.size() + HEADER + payload.length > segmentBytes) {
                channel.close();
                startSegment();
            }
            ByteBuffer buffer = ByteBuffer.allocate(HEADER + payload.length);
            buffer.putInt(payload.length);
            buffer.putInt(checksum(nextSequence, payload));
            buffer.put(payload);
            buffer.flip();
            while(buffer.hasRemaining()) channel.write(buffer);
            channel.force(false);
        } catch(IOException | RuntimeException e) {
            failed = true;
            throw e;
        }
        return nextSequence++;
    }

    public synchronized void checkpoint(long sequence) throws IOException {
        if (closed || channel == null) throw new IllegalStateException("wal is not open");
        while(segments.size() > 1 && segments.higherKey(segments.firstKey()) <= sequence + 1) {
            Files.delete(segments.firstEntry().getValue());
            segments.pollFirstEntry();
            sync(dir);
        }
    }

    @Override
    public void close() throws Exception {
        if (closed) return;
        closed = true;
        try (FileChannel l = lockChannel; FileChannel c = channel) {}
    }

    private void readSegment(Path path, boolean last, long checkpointSequence, Consumer<Entry> replay) throws IOException {
        try (FileChannel f = FileChannel.open(path, WRITE)) {
            f.force(true);
        }

        long size = Files.size(path);
        long end = 0;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
            while(size - end >= HEADER) {
                int length = in.readInt();
                int crc = in.readInt();
                long sequence = in.readLong();
                if (length < 0 || length > MAX_PAYLOAD || length > size - end - HEADER) break;
                byte[] payload = in.readNBytes(length);
                if (sequence != nextSequence || crc != checksum(sequence, payload)) break;
                if (sequence > checkpointSequence) {
                    replay.accept(new Entry(sequence, Command.deserialize(payload)));
                }
                nextSequence++;
                end += HEADER + length;
            }
        }
        if (end == size) return;
        if (!last) throw new IOException("corrupt record found in " + path + " at " + end);
        Path backup = path.resolveSibling(path.getFileName() + ".corrupt-" + System.nanoTime());
        Files.copy(path, backup);
        try (FileChannel f = FileChannel.open(backup, WRITE)) { f.force(true); }
        sync(dir);
        LOGGER.info("truncating {} at {}; copy saved to {}", path, end, backup);
        try (FileChannel f = FileChannel.open(path, WRITE)) {
            f.truncate(end);
            f.force(true);
        }
    }

    private void startSegment() throws IOException {
        Path path = dir.resolve(String.format("%020d.wal", nextSequence));
        channel = FileChannel.open(path, CREATE_NEW, WRITE, APPEND);
        sync(dir);
        segments.put(nextSequence, path);
    }

    private static int checksum(long sequence, byte[] payload) {
        CRC32C crc = new CRC32C();
        crc.update(ByteBuffer.allocate(12).putInt(payload.length).putLong(sequence).flip());
        crc.update(payload);
        return (int) crc.getValue();
    }

    private static void sync(Path directory) throws IOException {
        if (System.getProperty("os.name").startsWith("Windows")) return;
        try (FileChannel d = FileChannel.open(directory, READ)) { d.force(true); }
    }
}
