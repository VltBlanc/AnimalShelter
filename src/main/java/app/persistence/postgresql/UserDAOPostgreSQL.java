package app.persistence.postgresql;

import app.model.Permission;
import app.model.Role;
import app.model.User;
import app.persistence.dao.UserDAO;
import app.persistence.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * PostgreSQL implementation of {@link UserDAO}, based on plain JDBC.
 *
 * <p>No connection is kept as a field: each method opens its own connection from the
 * {@link ConnectionProvider} and closes it with try-with-resources. All queries use
 * {@link PreparedStatement} to prevent SQL injection.</p>
 *
 * <p>Instances should be obtained through {@link PostgreSQLDAOFactory#getUserDAO()}.</p>
 */
public class UserDAOPostgreSQL implements UserDAO {

    private static final String SELECT_USER =
            "SELECT id, username, password_hash, full_name FROM users WHERE username = ?";

    private static final String SELECT_ROLES =
            "SELECT r.id, r.name, rp.permission "
                    + "FROM user_roles ur "
                    + "JOIN roles r ON r.id = ur.role_id "
                    + "LEFT JOIN role_permissions rp ON rp.role_id = r.id "
                    + "WHERE ur.user_id = ? "
                    + "ORDER BY r.id";

    private static final String INSERT_USER =
            "INSERT INTO users (username, password_hash, full_name) VALUES (?, ?, ?) RETURNING id";

    private static final String INSERT_USER_ROLE =
            "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";

    private final ConnectionProvider connectionProvider;

    /**
     * Creates a DAO that obtains its connections from the given provider.
     *
     * @param connectionProvider source of database connections, must not be {@code null}
     * @throws NullPointerException if {@code connectionProvider} is {@code null}
     */
    public UserDAOPostgreSQL(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider must not be null");
    }
 

    /**
     * {@inheritDoc}
     *
     * <p>Runs one query on {@code users}, then one query joining {@code user_roles},
     * {@code roles} and {@code role_permissions}.</p>
     *
     * @param username the login name to look for, must not be {@code null}
     * @return the matching user with its roles, or {@link Optional#empty()} if absent
     * @throws NullPointerException if {@code username} is {@code null}
     * @throws DataAccessException  if a database error occurs or a stored permission is unknown
     */
    @Override
    public Optional<User> findByUsername(String username) {
        Objects.requireNonNull(username, "username must not be null");
        try (Connection connection = connectionProvider.getConnection()) {
            User user;
            try (PreparedStatement statement = connection.prepareStatement(SELECT_USER)) {
                statement.setString(1, username);
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setFullName(rs.getString("full_name"));
                }
            }
            user.setRoles(findRoles(connection, user.getId()));
            return Optional.of(user);
        } catch (SQLException e) {
            throw new DataAccessException("Unable to find user by username", e);
        }
    }

    /**
     * Loads the roles of a user, each with its permissions.
     *
     * @param connection open connection to use
     * @param userId     id of the user
     * @return the roles of the user, possibly empty
     * @throws SQLException        if the query fails
     * @throws DataAccessException if a stored permission does not match any {@link Permission}
     */
    private Set<Role> findRoles(Connection connection, int userId) throws SQLException {
        Map<Integer, Role> roles = new LinkedHashMap<>();
        Map<Integer, EnumSet<Permission>> permissions = new LinkedHashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ROLES)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    int roleId = rs.getInt("id");
                    if (!roles.containsKey(roleId)) {
                        Role role = new Role();
                        role.setId(roleId);
                        role.setName(rs.getString("name"));
                        roles.put(roleId, role);
                        permissions.put(roleId, EnumSet.noneOf(Permission.class));
                    }
                    String permission = rs.getString("permission");
                    if (permission != null) { // null when the role has no permission (LEFT JOIN)
                        permissions.get(roleId).add(toPermission(permission));
                    }
                }
            }
        }
        for (Map.Entry<Integer, Role> entry : roles.entrySet()) {
            // EnumSet keeps the enum declaration order: VIEW, ADD, UPDATE, DELETE.
            entry.getValue().setPermissions(permissions.get(entry.getKey()).toArray(new Permission[0]));
        }
        return new HashSet<>(roles.values());
    }

    /**
     * Converts a value of the {@code role_permissions.permission} column to a {@link Permission}.
     *
     * @param value the stored value
     * @return the matching permission
     * @throws DataAccessException if the value does not match any {@link Permission}
     */
    private static Permission toPermission(String value) {
        try {
            return Permission.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            throw new DataAccessException("Unknown permission stored in database: " + value, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Runs in a single transaction: the row in {@code users} and the rows in
     * {@code user_roles} are committed together, or rolled back together on any error.</p>
     *
     * <p>Each role is referenced by {@link Role#getId()} (its name is ignored), so the roles
     * must have been loaded from the database. A role without id is rejected before any
     * write; a role whose id does not exist makes the transaction roll back.</p>
     *
     * @param user the user to insert, must not be {@code null}
     * @throws NullPointerException if {@code user} is {@code null}
     * @throws DataAccessException  if a role has no id, or if the insertion fails (duplicate
     *                              username, unknown role, constraint violation, connection error...)
     */
    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "user must not be null");
        for (Role role : user.getRoles()) {
            if (role.getId() <= 0) {
                throw new DataAccessException("Role '" + role.getName()
                        + "' has no id: roles must be loaded from the database before saving a user");
            }
        }
        try (Connection connection = connectionProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int userId = insertUser(connection, user);
                insertUserRoles(connection, userId, user.getRoles());
                connection.commit();
                user.setId(userId); // only once the data is really stored
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Unable to save user", e);
        }
    }

    /**
     * Inserts the row of the user in the {@code users} table.
     *
     * @param connection open connection, in a transaction
     * @param user       the user to insert
     * @return the id generated by the database
     * @throws SQLException if the insertion fails
     */
    private int insertUser(Connection connection, User user) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_USER)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getFullName());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("No id returned after inserting user");
                }
                return rs.getInt(1);
            }
        }
    }

    /**
     * Inserts one row per role in the {@code user_roles} table, as a batch.
     *
     * @param connection open connection, in a transaction
     * @param userId     id of the user
     * @param roles      roles to link to the user
     * @throws SQLException if an insertion fails, for example because a role does not exist
     */
    private void insertUserRoles(Connection connection, int userId, Set<Role> roles) throws SQLException {
        if (roles.isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(INSERT_USER_ROLE)) {
            for (Role role : roles) {
                statement.setInt(1, userId);
                statement.setInt(2, role.getId());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /**
     * Rolls back the current transaction, keeping the original error as the main one.
     *
     * @param connection the connection whose transaction must be rolled back
     * @param cause      the error that triggered the rollback; a rollback failure is
     *                   attached to it as a suppressed exception
     */
    private static void rollback(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }
}
