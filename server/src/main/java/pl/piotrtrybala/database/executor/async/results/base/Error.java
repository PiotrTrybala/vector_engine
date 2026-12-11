package pl.piotrtrybala.database.executor.async.results.base;

public enum Error {
    UNAUTHORIZED("you are not authorized to perform this action"),
    INVALID_COMMAND("you provided invalid command syntax"),
    AUTHENTICATION("failed to authenticate"),
    HANDSHAKE("failed to handshake"),
    QUERY("query should start with QUERY command"),
    COLLECTION_NOT_FOUND("collection was not found"),
    COLLECTION_NOT_CREATED("collection was not created"),;

    private final String message;

    Error(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
