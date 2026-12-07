package app.persistence.dao;

import app.model.User;
import app.persistence.exception.DataAccessException;

import java.util.Optional;

/**
 * Data Access Object for {@link User}s and the roles attached to them.
 *
 * <p>The business layer only depends on this interface; the concrete implementation is
 * obtained from a {@link app.persistence.factory.DAOFactory}.</p>
 */
public interface UserDAO {

    /**
     * Finds a user by its login name, together with its roles and their permissions.
     *
     * @param username the login name to look for, must not be {@code null}
     * @return the matching user, or {@link Optional#empty()} if no user has this username
     * @throws NullPointerException if {@code username} is {@code null}
     * @throws DataAccessException  if the data source cannot be queried
     */
    Optional<User> findByUsername(String username);

    /**
     * Inserts a new user, then links it to each of its roles in the {@code user_roles} table.
     *
     * <p>The operation is atomic: either the user and all its role links are stored, or
     * nothing is. The roles must already exist in the data source; they are referenced by
     * their id. On success, the generated id is set on {@code user}.</p>
     *
     * @param user the user to insert, must not be {@code null}
     * @throws NullPointerException if {@code user} is {@code null}
     * @throws DataAccessException  if the user cannot be stored, for example because the
     *                              username is already taken or a role does not exist
     */
    void save(User user);
}
