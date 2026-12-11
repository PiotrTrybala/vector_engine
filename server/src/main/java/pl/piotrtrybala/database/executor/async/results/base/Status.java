package pl.piotrtrybala.database.executor.async.results.base;

public enum Status {
    OK("ok"),
    UNAUTHORIZED("unauthorized"),
    UNKNOWN_COMMAND("unknown_command"),
    NO_HANDSHAKE("no_handshake"),
    NO_QUERY("no_query"),
    NOT_FOUND("not_found"),
    NOT_CREATED("not_created");

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
