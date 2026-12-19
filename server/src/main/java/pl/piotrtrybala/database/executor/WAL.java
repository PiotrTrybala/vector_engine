package pl.piotrtrybala.database.executor;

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

    public record Entry(long seq, byte[] command) {}

    private record Pending(Entry entry, CompletableFuture<Long> future) {}

    private static final int HEADER_BYTES = 16;
    private static final int MAX_COMMAND_BYTES = 64 << 20;
    private static final int QUEUE_CAPACITY = 10_000;
    private static final int MAX_BATCH = 1_000;

    private final Path dir;
    private final long segmentBytes;
    private final Consumer<Entry> applier;
    private final ConcurrentSkipListMap<Long, Path> segments = new ConcurrentSkipListMap<>();

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();
    private final ArrayDeque<Pending> queue = new ArrayDeque<>();  // guarded by lock
    private long nextSeq = 1;                                      // guarded by lock
    private boolean closed;                                        // guarded by lock
    private Throwable failure;                                     // guarded by lock

    private FileChannel lockChannel;
    private FileChannel channel;   // writer thread only, once started
    private Thread writer;

    private WAL(Path dir, long segmentBytes, Consumer<Entry> applier) {
        this.dir = dir;
        this.segmentBytes = segmentBytes;
        this.applier = applier;
    }

    public static WAL open(Path dir, long segmentBytes, long checkpointSeq, Consumer<Entry> applier) throws IOException {
        Files.createDirectories(dir);
        WAL wal = new WAL(dir, segmentBytes, applier);
        boolean ok = false;
        try {
            wal.acquireDirectoryLock();
            wal.recover(checkpointSeq);
            wal.writer = new Thread(wal::writeLoop, "wal-writer");
            wal.writer.start();
            ok = true;
            return wal;
        } finally {
            if (!ok) wal.closeFiles();
        }
    }

    public CompletableFuture<Long> append(byte[] command) {
        if (command.length > MAX_COMMAND_BYTES) {
            throw new IllegalArgumentException("command too large: " + command.length);
        }

        byte[] copy = command.clone();
        CompletableFuture<Long> future = new CompletableFuture<>();
        lock.lock();
        try {
            while(queue.size() >= QUEUE_CAPACITY && !closed && failure == null) {
                notFull.awaitUninterruptibly();
            }
            if (failure != null) throw new IllegalStateException("WAL has failed", failure);
            if (closed) throw new IllegalStateException("WAL is closed");

            queue.add(new Pending(new Entry(nextSeq++, copy), future));
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
        return future;
    }

    public synchronized void checkpoint(long seq) throws IOException {
        while (segments.size() > 1) {
            Map.Entry<Long, Path> oldest = segments.firstEntry();
            if (segments.higherKey(oldest.getKey()) > seq + 1) break;
            Files.delete(oldest.getValue());
            segments.remove(oldest.getKey());
            syncDirectory();  // keep deletions ordered, so a crash cannot leave a gap
        }
    }

    @Override
    public void close() throws Exception {
        lock.lock();
        try {
            closed = true;
            notEmpty.signalAll();
            notFull.signalAll();
        } finally {
            lock.unlock();
        }
        boolean interrupted = false;
        while (writer.isAlive()) {
            try {
                writer.join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
        closeFiles();
    }

    private void writeLoop() {
        List<Pending> batch = new ArrayList<>();
        try {
            while (takeBatch(batch)) {
                for (Pending p : batch) write(p.entry());
                channel.force(false);  // one fsync for the whole batch
                for (Pending p : batch) {
                    applier.accept(p.entry());
                    // Completed off-thread so user callbacks cannot stall the writer.
                    p.future().completeAsync(() -> p.entry().seq());
                }
                batch.clear();
            }
        } catch (Throwable t) {
            // After a failed write, fsync or apply the state is unknown: stop for good.
            fail(t, batch);
        }
    }

    private boolean takeBatch(List<Pending> batch) {
        lock.lock();
        try {
            while (queue.isEmpty() && !closed) notEmpty.awaitUninterruptibly();
            while (!queue.isEmpty() && batch.size() < MAX_BATCH) batch.add(queue.poll());
            notFull.signalAll();
            return !batch.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    private void fail(Throwable t, List<Pending> batch) {
        lock.lock();
        try {
            failure = t;
            batch.addAll(queue);
            queue.clear();
            notFull.signalAll();
        } finally {
            lock.unlock();
        }
        batch.forEach(p -> p.future().completeExceptionally(t));
    }

    private void write(Entry e) throws IOException {
        int length = e.command().length;
        if (channel.size() > 0 && channel.size() + HEADER_BYTES + length > segmentBytes) {
            channel.force(true);
            channel.close();
            startSegment(e.seq());
        }
        ByteBuffer buf = ByteBuffer.allocate(HEADER_BYTES + length);
        buf.putInt(length)
                .putInt(checksum(length, e.seq(), e.command()))
                .putLong(e.seq())
                .put(e.command())
                .flip();
        while (buf.hasRemaining()) channel.write(buf);
    }

    private void recover(long checkpointSeq) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(p -> p.getFileName().toString().endsWith(".wal")).forEach(p -> {
                String name = p.getFileName().toString();
                segments.put(Long.parseLong(name.substring(0, name.length() - 4)), p);
            });
        }
        if (segments.isEmpty()) {
            nextSeq = checkpointSeq + 1;
            startSegment(nextSeq);
            return;
        }
        nextSeq = segments.firstKey();
        if (nextSeq > checkpointSeq + 1) {
            throw new IOException("Log is missing entries after checkpoint " + checkpointSeq);
        }
        for (Map.Entry<Long, Path> segment : segments.entrySet()) {
            if (segment.getKey() != nextSeq) {
                throw new IOException("Gap in log before " + segment.getValue());
            }
            boolean last = segment.getKey().equals(segments.lastKey());
            replaySegment(segment.getValue(), last, checkpointSeq);
        }
        if (nextSeq <= checkpointSeq) {
            throw new IOException("Log ends before checkpoint " + checkpointSeq);
        }
        channel = FileChannel.open(segments.lastEntry().getValue(), WRITE, APPEND);
    }

    private void replaySegment(Path path, boolean last, long checkpointSeq) throws IOException {
        long validEnd = 0;
        long size = Files.size(path);
        try (FileChannel in = FileChannel.open(path, READ);
             DataInputStream data = new DataInputStream(
                     new BufferedInputStream(Channels.newInputStream(in)))) {
            while (size - validEnd >= HEADER_BYTES) {
                int length = data.readInt();
                int crc = data.readInt();
                long seq = data.readLong();
                if (length < 0 || length > MAX_COMMAND_BYTES
                        || length > size - validEnd - HEADER_BYTES) break;
                byte[] command = data.readNBytes(length);
                if (crc != checksum(length, seq, command) || seq != nextSeq) break;
                if (seq > checkpointSeq) applier.accept(new Entry(seq, command));
                nextSeq++;
                validEnd += HEADER_BYTES + length;
            }
        }
        if (validEnd == size) return;
        // A bad tail on the newest segment is a torn write from a crash. Elsewhere it is corruption.
        if (!last) throw new IOException("Corrupt record in " + path + " at offset " + validEnd);
        try (FileChannel out = FileChannel.open(path, WRITE)) {
            out.truncate(validEnd);
            out.force(true);
        }
    }

    private void startSegment(long firstSeq) throws IOException {
        Path path = dir.resolve(String.format("%020d.wal", firstSeq));
        channel = FileChannel.open(path, CREATE_NEW, WRITE, APPEND);
        syncDirectory();
        segments.put(firstSeq, path);
    }

    private static int checksum(int length, long seq, byte[] command) {
        CRC32C crc = new CRC32C();
        crc.update(ByteBuffer.allocate(12).putInt(length).putLong(seq).flip());
        crc.update(command);
        return (int) crc.getValue();
    }

    private void acquireDirectoryLock() throws IOException {
        lockChannel = FileChannel.open(dir.resolve("LOCK"), CREATE, WRITE);
        FileLock fileLock = lockChannel.tryLock();
        if (fileLock == null) throw new IOException("WAL already in use: " + dir);
    }

    private void syncDirectory() throws IOException {
        if (System.getProperty("os.name").startsWith("Windows")) return;
        try (FileChannel d = FileChannel.open(dir, READ)) {
            d.force(true);
        }
    }

    private void closeFiles() {
        try (FileChannel l = lockChannel; FileChannel c = channel) {
            // try-with-resources closes both
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
