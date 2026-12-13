package app.business;

import app.model.User;
import app.persistence.dao.UserDAO;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory user store for authentication tests.
 */
class FakeUserDAO implements UserDAO {

    /** Test users indexed by login name. */
    private final Map<String, User> users = new HashMap<>();

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    /**
     * Stores a test user, replacing any entry with the same username.
     * @param user the test user to store
     */
    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
    }
}
