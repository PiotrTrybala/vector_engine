package pl.piotrtrybala.database.executor.async.results;

public abstract class BaseResult {

    protected Status status;
    protected Error error;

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
}
