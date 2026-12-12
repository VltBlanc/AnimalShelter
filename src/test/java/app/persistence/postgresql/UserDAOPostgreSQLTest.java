package app.persistence.postgresql;

import app.model.Permission;
import app.model.Role;
import app.model.User;
import app.persistence.dao.UserDAO;
import app.persistence.exception.DataAccessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Integration tests of {@link UserDAOPostgreSQL} against a real PostgreSQL database.
 *
 * <p>The database is configured with the environment variables {@code TEST_DB_URL},
 * {@code TEST_DB_USER} and {@code TEST_DB_PASSWORD}; when one of them is missing, all
 * tests are skipped. Before the tests, {@code database/schema.sql} is applied to that
 * database; the script is idempotent, so existing tables and data are kept.</p>
 *
 * <p>Each test works with a uniquely named user and role, which are deleted after the test,
 * so the tests do not interfere with existing data.</p>
 */
class UserDAOPostgreSQLTest {

    private static String url;
    private static String dbUser;
    private static String dbPassword;

    /** Schema script, relative to the project root (Maven's working directory for tests). */
    private static final Path SCHEMA = Path.of("database", "schema.sql");

    private ConnectionProvider connectionProvider;
    private PostgreSQLDAOFactory factory;
    private UserDAO userDAO;

    private String testUsername;
    private String testRoleName;
    private Role testRole;

    /**
     * Reads the test database settings, skips all tests if they are not provided, then
     * applies the schema script to the test database.
     *
     * @throws IOException  if the schema script cannot be read
     * @throws SQLException if the schema script fails
     */
    @BeforeAll
    static void prepareDatabase() throws IOException, SQLException {
        url = System.getenv("TEST_DB_URL");
        dbUser = System.getenv("TEST_DB_USER");
        dbPassword = System.getenv("TEST_DB_PASSWORD");
        assumeTrue(url != null && dbUser != null && dbPassword != null,
                "TEST_DB_URL, TEST_DB_USER and TEST_DB_PASSWORD are not all set: skipping database tests");

        // A plain Statement is acceptable here: the SQL comes from a versioned file, not from
        // user input. The PostgreSQL driver runs the multi-statement script in one call.
        String script = Files.readString(SCHEMA);
        try (Connection connection = new ConnectionProvider(url, dbUser, dbPassword).getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(script);
        }
    }

    /**
     * Creates the DAO and inserts a dedicated role with the VIEW and ADD permissions.
     *
     * @throws SQLException if the test role cannot be inserted
     */
    @BeforeEach
    void setUp() throws SQLException {
        connectionProvider = new ConnectionProvider(url, dbUser, dbPassword);
        factory = new PostgreSQLDAOFactory(connectionProvider);
        userDAO = factory.getUserDAO();

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        testUsername = "junit_user_" + suffix;
        testRoleName = "JUNIT_ROLE_" + suffix;
        testRole = insertRole(testRoleName, Permission.VIEW, Permission.ADD);
    }

    /**
     * Deletes the user and role created by the test. Links in {@code user_roles} and
     * {@code role_permissions} are removed by {@code ON DELETE CASCADE}.
     *
     * @throws SQLException if the cleanup fails
     */
    @AfterEach
    void tearDown() throws SQLException {
        try (Connection connection = connectionProvider.getConnection()) {
            execute(connection, "DELETE FROM users WHERE username = ?", testUsername);
            execute(connection, "DELETE FROM roles WHERE name = ?", testRoleName);
        }
    }

    @Test
    void saveThenFindByUsernameReturnsSameUserWithRoles() {
        User user = new User(0, testUsername, "$2a$10$fakeHashForTestsOnly", "JUnit User", Set.of(testRole));

        userDAO.save(user);

        assertTrue(user.getId() > 0, "save must set the generated id");
        Optional<User> found = userDAO.findByUsername(testUsername);
        assertTrue(found.isPresent());
        User loaded = found.get();
        assertEquals(user.getId(), loaded.getId());
        assertEquals(testUsername, loaded.getUsername());
        assertEquals(user.getPasswordHash(), loaded.getPasswordHash());
        assertEquals("JUnit User", loaded.getFullName());

        assertEquals(1, loaded.getRoles().size());
        Role loadedRole = loaded.getRoles().iterator().next();
        assertEquals(testRole.getId(), loadedRole.getId());
        assertEquals(testRoleName, loadedRole.getName());
        assertEquals(EnumSet.of(Permission.VIEW, Permission.ADD), EnumSet.copyOf(List.of(loadedRole.getPermissions())));
    }

    @Test
    void findByUsernameReturnsEmptyForUnknownUser() {
        assertTrue(userDAO.findByUsername(testUsername).isEmpty());
    }

    @Test
    void saveWithUnknownRoleThrowsAndLeavesNothingInDatabase() throws SQLException {
        // Positive id that no SERIAL value will reach in a test database: passes the id check,
        // then violates the foreign key on user_roles after the user row has been inserted.
        Role unknownRole = new Role(Integer.MAX_VALUE, "JUNIT_UNKNOWN_ROLE", new Permission[]{Permission.VIEW});
        User user = new User(0, testUsername, "$2a$10$fakeHashForTestsOnly", "JUnit User",
                Set.of(testRole, unknownRole));

        assertThrows(DataAccessException.class, () -> userDAO.save(user));

        assertEquals(0, user.getId(), "the id must not be set when save fails");
        assertFalse(userDAO.findByUsername(testUsername).isPresent());
        assertEquals(0, countUserRolesOf(testRole), "no role link must remain after rollback");
    }

    @Test
    void saveWithRoleWithoutIdThrowsAndLeavesNothingInDatabase() {
        Role roleWithoutId = new Role(0, testRoleName, new Permission[]{Permission.VIEW});
        User user = new User(0, testUsername, "$2a$10$fakeHashForTestsOnly", "JUnit User", Set.of(roleWithoutId));

        assertThrows(DataAccessException.class, () -> userDAO.save(user));

        assertFalse(userDAO.findByUsername(testUsername).isPresent());
    }

    @Test
    void factoryReturnsTheSameUserDAOInstance() {
        assertSame(userDAO, factory.getUserDAO());
    }

    // ---------------------------------------------------------------------------------
    // Helpers using plain JDBC, independent from the DAO under test
    // ---------------------------------------------------------------------------------

    private Role insertRole(String name, Permission... permissions) throws SQLException {
        try (Connection connection = connectionProvider.getConnection()) {
            int id;
            try (PreparedStatement statement =
                         connection.prepareStatement("INSERT INTO roles (name) VALUES (?) RETURNING id")) {
                statement.setString(1, name);
                try (ResultSet rs = statement.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO role_permissions (role_id, permission) VALUES (?, ?)")) {
                for (Permission permission : permissions) {
                    statement.setInt(1, id);
                    statement.setString(2, permission.name());
                    statement.executeUpdate();
                }
            }
            return new Role(id, name, permissions);
        }
    }

    private int countUserRolesOf(Role role) throws SQLException {
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement("SELECT COUNT(*) FROM user_roles WHERE role_id = ?")) {
            statement.setInt(1, role.getId());
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void execute(Connection connection, String sql, String parameter) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, parameter);
            statement.executeUpdate();
        }
    }
}
