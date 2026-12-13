package app.business.exception;

/**
 * Thrown when authentication is refused.
 */
public class AuthenticationException extends Exception {

    /**
     * Creates an authentication failure with the supplied message.
     *
     * @param message the error message
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
