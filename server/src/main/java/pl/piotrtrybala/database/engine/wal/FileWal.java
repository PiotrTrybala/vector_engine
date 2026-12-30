package pl.piotrtrybala.database.engine.wal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.zip.CRC32C;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.COPY_ATTRIBUTES;
import static java.nio.file.StandardOpenOption.*;

public class FileWal implements WAL, AutoCloseable {

    private static final Logger LOGGER = LogManager.getLogger(FileWal.class);

    private static final int HEADER = 16;
    private static final int MAX_PAYLOAD = 64 << 20;

    private final Path walPath = Path.of("wal/db.wal");
    private final long maxWalSize;

    private FileChannel lockChannel;
    private FileChannel channel;
    private long nextSequence;
    private boolean failed, closed;

    private FileWal(long maxWalSize) {
        this.maxWalSize = maxWalSize;
    }

    public static WAL open(long maxWalSize) throws IOException {
        FileWal wal = new FileWal(maxWalSize);
        Path dir = wal.walPath.getParent();
        Files.createDirectories(dir);
        sync(dir.getParent());

        wal.lockChannel = FileChannel.open(dir.resolve("LOCK"), CREATE, WRITE);
        boolean locked = false;
        try {
            locked = wal.lockChannel.tryLock() != null;
        } catch (OverlappingFileLockException ignored) {
            // already open in this JVM
        } finally {
            if (!locked) wal.lockChannel.close();
        }
        if (!locked) throw new IOException("wal already in use: " + wal.walPath);
        return wal;
    }

    @Override
    public long append(byte[] payload) throws IOException {
        if (closed || failed || channel == null) throw new IllegalStateException("wal is not writable");
        if (payload.length > MAX_PAYLOAD)
            throw new IllegalArgumentException("payload is too large: " + payload.length);
        if (channel.size() + HEADER + payload.length > maxWalSize)
            throw new IllegalStateException("wal is full, checkpoint is needed");
        try {
            writeLog(payload);
        } catch (IOException e) {
            failed = true;
            throw e;
        }
        return nextSequence++;
    }

    @Override
    public void recover(long checkpointSequence, Consumer<Entry> applier) throws IOException {
        if (closed || channel != null || failed) throw new IllegalStateException("cannot recover");
        failed = true;

        if (!Files.exists(walPath)) Files.createFile(walPath);
        readLog(checkpointSequence, applier);
        channel = FileChannel.open(walPath, WRITE, APPEND);
        channel.force(true);
        sync(walPath.getParent());
        failed = false;
    }

    @Override
    public void checkpoint(long sequence) throws IOException {
        if (closed || failed || channel == null) throw new IllegalStateException("wal is not writable");
        if (sequence >= nextSequence) throw new IllegalArgumentException("unknown sequence " + sequence);

        Path tmp = walPath.resolveSibling("db.wal.tmp");
        try {
            try (FileChannel in = FileChannel.open(walPath, READ);
                 FileChannel out = FileChannel.open(tmp, CREATE, TRUNCATE_EXISTING, WRITE)) {
                long offset = 0;
                ByteBuffer header = ByteBuffer.allocate(HEADER);
                while (offset < in.size()) {
                    header.clear();
                    while (header.hasRemaining()) {
                        if (in.read(header, offset + header.position()) < 0)
                            throw new IOException("unexpected end of wal");
                    }
                    if (header.getLong(8) > sequence) break;
                    offset += HEADER + header.getInt(0);
                }
                long size = in.size();
                while (offset < size) offset += in.transferTo(offset, size - offset, out);
                out.force(true);
            }
            channel.close();
            Files.move(tmp, walPath, ATOMIC_MOVE);  // old or new file, never a mix
            sync(walPath.getParent());
            channel = FileChannel.open(walPath, WRITE, APPEND);
        } catch (IOException e) {
            failed = true;
            throw e;
        }
    }

    @Override
    public void close() throws Exception {
        if (closed) return;
        closed = true;
        try (FileChannel l = lockChannel; FileChannel c = channel) {
        }
    }

    private void readLog(long checkpointSequence, Consumer<Entry> applier) throws IOException {
        try (FileChannel f = FileChannel.open(walPath, WRITE)) {
            f.force(true);
        }
        long size = Files.size(walPath);
        long end = 0;
        long expected = -1;  // taken from the first record
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(walPath)))) {
            while (size - end >= HEADER) {
                int length = in.readInt();
                int crc = in.readInt();
                long sequence = in.readLong();
                if (length < 0 || length > MAX_PAYLOAD || length > size - end - HEADER) break;
                byte[] payload = in.readNBytes(length);
                if (crc != checksum(sequence, payload) || (expected >= 0 && sequence != expected)) break;
                if (expected < 0 && sequence > checkpointSequence + 1)
                    throw new IOException("wal entries are missing after " + checkpointSequence);
                if (sequence > checkpointSequence) applier.accept(new Entry(sequence, payload));
                expected = sequence + 1;
                end += HEADER + length;
            }
        }
        if (expected >= 0 && expected <= checkpointSequence)
            throw new IOException("wal ends before checkpoint " + checkpointSequence);
        nextSequence = expected >= 0 ? expected : checkpointSequence + 1;

        if (end < size) {
            Path backup = walPath.resolveSibling("db.wal.corrupt-" + System.nanoTime());
            Files.copy(walPath, backup, COPY_ATTRIBUTES);
            try (FileChannel f = FileChannel.open(backup, WRITE)) {
                f.force(true);
            }
            sync(walPath.getParent());
            LOGGER.warn("truncating wal at {}, copy saved to {}", end, backup);
            try (FileChannel f = FileChannel.open(walPath, WRITE)) {
                f.truncate(end);
                f.force(true);
            }
        }
    }

    private void writeLog(byte[] payload) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(HEADER + payload.length);
        buffer.putInt(payload.length);
        buffer.putInt(checksum(nextSequence, payload));
        buffer.putLong(nextSequence);
        buffer.put(payload);
        buffer.flip();
        while (buffer.hasRemaining()) channel.write(buffer);
        channel.force(false);
    }

    private static int checksum(long sequence, byte[] payload) {
        CRC32C crc = new CRC32C();
        crc.update(ByteBuffer.allocate(12).putInt(payload.length).putLong(sequence).flip());
        crc.update(payload);
        return (int) crc.getValue();
    }

    private static void sync(Path directory) throws IOException {
        if (System.getProperty("os.name").startsWith("Windows")) return;
        try (FileChannel d = FileChannel.open(directory, READ)) {
            d.force(true);
        }
    }
}
