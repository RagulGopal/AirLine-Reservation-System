package exception;

import java.sql.SQLException;

/**
 * Wraps SQLExceptions with additional context (SQL state, error code) for the service layer.
 */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 3L;

    private final String sqlState;
    private final int errorCode;

    public DatabaseException(String message, SQLException cause) {
        super(message + " [SQLState: " + cause.getSQLState() + ", ErrorCode: " + cause.getErrorCode() + "]", cause);
        this.sqlState = cause.getSQLState();
        this.errorCode = cause.getErrorCode();
    }

    public String getSqlState() { return sqlState; }
    public int getErrorCode() { return errorCode; }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    @Override
    public synchronized SQLException getCause() {
        return (SQLException) super.getCause();
    }
}
