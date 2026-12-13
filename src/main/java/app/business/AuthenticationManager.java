package app.business;

import app.business.exception.AuthenticationException;
import app.model.User;
import app.persistence.dao.UserDAO;
import app.security.PasswordEncoder;

/**
 * Checks user credentials and requires at least one role.
 */
public class AuthenticationManager {

    private static final String LOGIN_FAILED = "Connexion refusée.";

    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a manager with the supplied user lookup and password verifier.
     *
     * @param userDAO the user repository
     * @param passwordEncoder the password verifier
     */
    public AuthenticationManager(UserDAO userDAO, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Verifies the credentials and checks that the user has at least one role.
     *
     * @param username the login name
     * @param password the supplied password
     * @return the authenticated user
     * @throws AuthenticationException if credentials are invalid or the user has no role
     * @throws app.persistence.exception.DataAccessException if the user lookup fails
     */
    public User authenticate(String username, String password) throws AuthenticationException {
        User user = userDAO.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException(LOGIN_FAILED));

        if (!passwordEncoder.matches(password, user.getPasswordHash()) || user.getRoles().isEmpty()) {
            throw new AuthenticationException(LOGIN_FAILED);
        }

        return user;
    }
}
