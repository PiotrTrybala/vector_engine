package pl.piotrtrybala.database.engine.executor.enums;

public enum ExecutorError {

    UNSUPPORTED_COMMAND_TYPE("this query type is not supported by engine"),
    INVALID_RESULT_TYPE("this result type is not defined correctly"),
    WAL("failed to update WAL sequence"),;

    private final String reason;

    ExecutorError(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
