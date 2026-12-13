package app.business;

import app.business.exception.AuthenticationException;
import app.model.Permission;
import app.model.Role;
import app.model.User;
import app.security.BCryptPasswordEncoder;
import app.security.PasswordEncoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests authentication without PostgreSQL.
 */
class AuthenticationManagerTest {

    private AuthenticationManager manager;
    private User user;

    /** Creates a fresh user with a role and a BCrypt password hash. */
    @BeforeEach
    void setUp() {
        FakeUserDAO dao = new FakeUserDAO();
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        Role role = new Role(1, "MEMBER", new Permission[]{Permission.VIEW});

        user = new User(1, "alice", encoder.hash("test123"), "Alice", Set.of(role));

        dao.save(user);

        manager = new AuthenticationManager(dao, encoder);
    }

    /**
     * Verifies that valid credentials return the stored user.
     * @throws AuthenticationException if valid credentials are unexpectedly rejected
     */
    @Test
    void correctPasswordReturnsUser() throws AuthenticationException {
        User result = manager.authenticate("alice", "test123");

        assertSame(user, result);
    }

    /** Verifies that an incorrect password is rejected. */
    @Test
    void wrongPasswordThrowsAuthenticationException() {
        assertThrows(AuthenticationException.class,
                () -> manager.authenticate("alice", "wrong"));
    }

    /** Verifies that an unknown username is rejected. */
    @Test
    void unknownUserThrowsAuthenticationException() {
        assertThrows(AuthenticationException.class,
                () -> manager.authenticate("unknown", "test123"));
    }
}
