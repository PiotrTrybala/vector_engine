package pl.piotrtrybala.database.engine.storage;

import java.sql.SQLException;

public class RepositoryException extends Exception {

    private final ErrorCode code;

    public enum ErrorCode { NAMESPACE_ALREADY_EXISTS, STORAGE_FAILURE }

    public RepositoryException(ErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public RepositoryException(String message) {
        super(message);
        this.code = ErrorCode.STORAGE_FAILURE;
    }

    public ErrorCode getCode() {
        return code;
    }
}
