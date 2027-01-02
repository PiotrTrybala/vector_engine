package pl.piotrtrybala.database.engine.executor.database.results.base;

public enum Status {
    OK("ok"),
    UNAUTHORIZED("unauthorized"),
    UNKNOWN_COMMAND("unknown_command"),
    NO_HANDSHAKE("no_handshake"),
    NO_QUERY("no_query"),
    NOT_FOUND("not_found"),
    NOT_CREATED("not_created"),
    NOT_UPDATED("not_updated"),
    NOT_IMPLEMENTED("not_implemented"),
    NOT_IN_SYNC("not_in_sync"),
    NO_DATA("no_data"),
    NOT_PARSED("not_parsed"),
    INVALID("invalid"),
    NOT_DELETED("not_deleted"),;

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
