package pl.piotrtrybala.database.engine;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.engine.security.session.Session;
import pl.piotrtrybala.database.engine.storage.types.Namespace;
import pl.piotrtrybala.database.engine.storage.types.User;
import tlschannel.ServerTlsChannel;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class EngineContext {

    public enum ContextMode {
        EXECUTION,
        RECOVER
    }

    private static final Logger LOGGER = LogManager.getLogger(EngineContext.class.getName());

    private final ByteChannel channel;
    private final Queue<ByteBuffer> writeQueue = new ConcurrentLinkedQueue<>();

    private volatile SelectionKey key;
    private volatile Runnable wakeup = () -> {};
    private volatile Session session;
    private volatile Namespace currentNamespace;

    private volatile boolean handshake;
    private volatile boolean query;
    private volatile boolean busy;
    private volatile boolean closeRequested;

    private volatile ContextMode mode = ContextMode.EXECUTION;

    public EngineContext(boolean tls, SSLContext ssl, SocketChannel channel) {
        this.channel = tls ? ServerTlsChannel.newBuilder(channel, ssl).build() : channel;
    }

    private EngineContext() {
        this.channel = null;
        this.mode = ContextMode.RECOVER;
    }

    public static EngineContext forRecovery() {
        return new EngineContext();
    }

    void attach(SelectionKey key, Runnable wakeup) {
        this.key = key;
        this.wakeup = wakeup;
    }

    public void attachKey(SelectionKey key) {
        this.key = key;
    }

    SelectionKey key() {
        return key;
    }

    public ByteChannel getChannel() {
        return channel;
    }

    public boolean isAuthenticated() {
        return session != null;
    }

    public Session getSession() {
        return session;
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
        return handshake;
    }

    public void setHandshake(boolean handshake) {
        this.handshake = handshake;
    }

    public boolean isQuery() {
        return query;
    }

    public void setQuery(boolean query) {
        this.query = query;
    }

    public ContextMode getMode() {
        return mode;
    }

    public void setMode(ContextMode mode) {
        this.mode = mode;
    }

    /** True while a worker is executing this client's commands. */
    boolean isBusy() {
        return busy;
    }

    void setBusy(boolean busy) {
        this.busy = busy;
    }

    boolean isCloseRequested() {
        return closeRequested;
    }

    public void write(byte[] data) throws IOException {
        if (mode == ContextMode.RECOVER || data.length == 0) return;
        writeQueue.add(ByteBuffer.wrap(data));
    }

    public void flush() throws IOException {
        if (mode == ContextMode.RECOVER) return;
        wakeup.run();
    }

    /** Closes the connection once the queued data has been sent. */
    public void close() {
        if (mode == ContextMode.RECOVER) return;
        closeRequested = true;
        wakeup.run();
    }

    /** Selector thread only. Returns false if the socket cannot take more data yet. */
    boolean drain() throws IOException {
        ByteBuffer buffer;
        while ((buffer = writeQueue.peek()) != null) {
            channel.write(buffer);  // with TLS this may throw Needs...Exception
            if (buffer.hasRemaining()) return false;
            writeQueue.poll();
        }
        return true;
    }

    /** Selector thread only. */
    void closeNow() {
        writeQueue.clear();
        SelectionKey current = key;
        if (current != null) current.cancel();
        try {
            if (channel != null && channel.isOpen()) channel.close();
        } catch (IOException e) {
            LOGGER.warn("failed to close connection: {}", e.getMessage());
        }
    }
}