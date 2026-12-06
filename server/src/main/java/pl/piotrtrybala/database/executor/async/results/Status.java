package pl.piotrtrybala.database.executor.async.results;

public enum Status {
    OK("ok"),
    UNAUTHORIZED("unauthorized"),
    UNKNOWN_COMMAND("unknown_command"),
    NO_HANDSHAKE("no_handshake");

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
