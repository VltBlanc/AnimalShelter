package app.business.exception;

/**
 * Thrown when authentication is refused.
 */
public class AuthenticationException extends Exception {

    /**
     * @param message the error message
     */
    public AuthenticationException(String message) {
        super(message);
    }
}