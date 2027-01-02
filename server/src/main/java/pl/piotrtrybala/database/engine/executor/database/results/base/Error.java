package pl.piotrtrybala.database.engine.executor.database.results.base;

public enum Error {
    UNAUTHORIZED("you are not authorized to perform this action"),
    INVALID_COMMAND("you provided invalid command syntax"),
    AUTHENTICATION("failed to authenticate"),
    HANDSHAKE("failed to handshake"),
    QUERY("query should start with QUERY command"),
    NAMESPACE_NOT_FOUND("namespace was not found"),
    EMBEDDINGS_NOT_UPDATED("embeddings could not updated"),
    METADATA_NOT_UPDATED("embeddings metadata could not updated"),
    EMBEDDING_NOT_FOUND("embedding was not found"),
    NO_ID("id was not found"),
    NOT_IMPLEMENTED("feature is not implemented"),
    NOT_IN_SYNC("index is not synchronized"),
    NOT_SUPPORTED("action is not supported"),
    EMBEDDINGS_NOT_FOUND("embeddings could not be found"),
    FAILED_TO_PARSE("failed to parse commands"),
    INVALID_DATATYPE("invalid datatype"),
    WHERE_REQUIRED("where clause is required for this command"),
    FAILED_TO_DELETE("failed to delete embeddings from index"),;

    private final String message;

    Error(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
