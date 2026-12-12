package app.persistence.exception;

/**
 * Unchecked exception thrown by the persistence layer when data cannot be read or written.
 *
 * <p>It hides technology-specific exceptions (such as {@link java.sql.SQLException}) so that
 * the business layer does not depend on JDBC.</p>
 */
public class DataAccessException extends RuntimeException {

    /**
     * Creates an exception with a message.
     *
     * @param message description of the failure
     */
    public DataAccessException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and the underlying cause.
     *
     * @param message description of the failure
     * @param cause   the original exception, for example a {@link java.sql.SQLException}
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
