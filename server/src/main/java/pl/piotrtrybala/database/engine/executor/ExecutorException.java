package pl.piotrtrybala.database.engine.executor;

import java.sql.SQLException;

public class ExecutorException extends Exception {

    private SQLException sqlException;

    public ExecutorException(String message) {
        super(message);
    }

    public ExecutorException(String message, SQLException sqlException) {
        super(message);
        this.sqlException = sqlException;
    }

    public SQLException getSqlException() {
        return sqlException;
    }
}
