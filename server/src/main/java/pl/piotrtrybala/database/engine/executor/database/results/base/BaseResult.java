package pl.piotrtrybala.database.engine.executor.database.results.base;

public abstract class BaseResult {

    protected Status status;
    protected Error error;
    protected Source source;

    public BaseResult(Source source) {
        this.source = source;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Error getError() {
        return error;
    }

    public void setError(Error error) {
        this.error = error;
    }

    public Source getSource() {
        return source;
    }

    public boolean isQueryError() {
        return error != null && source == Source.QUERY;
    }

    public boolean isHandshakeError() {
        return error != null && source == Source.HANDSHAKE;
    }
}
