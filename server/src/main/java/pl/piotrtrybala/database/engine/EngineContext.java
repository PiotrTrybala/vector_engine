package pl.piotrtrybala.database.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.engine.security.session.Session;
import pl.piotrtrybala.database.engine.storage.types.Namespace;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class EngineContext {

    public enum ContextMode {
        EXECUTION,
        RECOVER
    }

    private static final Logger LOGGER = LogManager.getLogger(EngineContext.class.getName());

    private final SocketChannel channel;
    private final Lock writeLock = new ReentrantLock();
    private final Deque<ByteBuffer> writeQueue = new ArrayDeque<>();

    private volatile SelectionKey key;
    private volatile Session session = null;
    private volatile Namespace currentNamespace = null;

    private volatile boolean isHandshake = false;
    private volatile boolean isQuery = false;

    private volatile ContextMode mode = ContextMode.EXECUTION;

    public EngineContext(SocketChannel channel) {
        this.channel = channel;
    }

    public void attachKey(SelectionKey key) {
        this.key = key;
    }

    public SocketChannel getChannel() {
        return this.channel;
    }

    public boolean isAuthenticated() {
        return this.session != null;
    }

    public Session getSession() {
        return this.session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public void createSession(User user) {
        this.session = Session.create(user);
    }

    public Namespace getCurrentCollection() {
        return currentNamespace;
    }

    public void setCurrentCollection(Namespace namespace) {
        this.currentNamespace = namespace;
    }

    public boolean isHandshake() {
        return isHandshake;
    }

    public void setHandshake(boolean handshake) {
        isHandshake = handshake;
    }

    public boolean isQuery() {
        return isQuery;
    }

    public void setQuery(boolean query) {
        isQuery = query;
    }

    public ContextMode getMode() {
        return mode;
    }

    public void setMode(ContextMode mode) {
        this.mode = mode;
    }

    public void write(byte[] data) throws IOException {
        if (mode == ContextMode.RECOVER) return;

        if (data.length == 0) {
            return;
        }

        writeLock.lock();

        try {
            writeQueue.addLast(ByteBuffer.wrap(data));
            enableWrite();
        } finally {
            writeLock.unlock();
        }
    }

    public void flush() throws IOException {
        if (mode == ContextMode.RECOVER) return;

        writeLock.lock();
        try {
            while(!writeQueue.isEmpty()) {
                ByteBuffer buffer = writeQueue.peekFirst();
                int written = channel.write(buffer);
                if (written == 0 || buffer.hasRemaining()) {
                    enableWrite();
                    return;
                }
                writeQueue.pollFirst();
            }
            disableWrite();
        } finally {
            writeLock.unlock();
        }
    }

    private void enableWrite() {
        SelectionKey currentKey = this.key;
        if (currentKey != null && currentKey.isValid()) {
            int ops = currentKey.interestOps();
            if ((ops & SelectionKey.OP_WRITE) == 0) {
                currentKey.interestOps(ops | SelectionKey.OP_WRITE);
                Selector selector = currentKey.selector();
                if (selector != null) {
                    selector.wakeup();
                }
            }
        }
    }

    private void disableWrite() {
        SelectionKey currentKey = this.key;
        if (currentKey != null && currentKey.isValid()) {
            int ops = currentKey.interestOps();
            if ((ops & SelectionKey.OP_WRITE) != 0) {
                currentKey.interestOps(ops & ~SelectionKey.OP_WRITE);
            }
        }
    }

    public void close() {
        if (mode == ContextMode.RECOVER) return;

        writeLock.lock();
        try {
            writeQueue.clear();
            SelectionKey currentKey = this.key;
            if (currentKey != null) {
                currentKey.cancel();
            }
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
        } catch (IOException e) {
            LOGGER.error("failed to close socket channel: {}", e.getMessage());
        } finally {
            writeLock.unlock();
        }
    }

}
