package app.persistence.postgresql;

import app.business.AuthenticationManager;
import app.business.LoginFacade;
import app.business.UserMapper;
import app.persistence.dao.UserDAO;
import app.persistence.factory.DAOFactory;
import app.security.BCryptPasswordEncoder;
import app.security.PasswordEncoder;

import java.util.Objects;

/**
 * Concrete {@link DAOFactory} producing DAOs backed by a PostgreSQL database.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * DAOFactory factory = DAOFactory.getDAOFactory(DAOFactory.Type.POSTGRESQL);
 * UserDAO userDAO = factory.getUserDAO();
 * }</pre>
 *
 * <p>The public constructor remains available to supply explicit settings, for example in
 * integration tests:</p>
 * <pre>{@code
 * DAOFactory factory = new PostgreSQLDAOFactory(new ConnectionProvider(url, user, password));
 * }</pre>
 */
public class PostgreSQLDAOFactory extends DAOFactory {

    private final ConnectionProvider connectionProvider;
    private final LoginFacade facade;

    /**
     * Creates a factory whose DAOs use the given connection provider.
     *
     * @param connectionProvider source of database connections, must not be {@code null}
     * @throws NullPointerException if {@code connectionProvider} is {@code null}
     */
    public PostgreSQLDAOFactory(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider must not be null");
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        AuthenticationManager manager = new AuthenticationManager(this.getUserDAO(), encoder);
        UserMapper mapper = new UserMapper();
        this.facade = new LoginFacade(manager, mapper);
    }
    /**
     * Returns the facade to use with the factory
     */
    public LoginFacade getFacade() {
        return facade;
    }

    /**
     * Creates a factory configured from the environment variables {@code DB_URL},
     * {@code DB_USER} and {@code DB_PASSWORD}, with local defaults when they are not set.
     *
     * <p>Called by {@link DAOFactory#getDAOFactory(DAOFactory.Type)}; application code
     * should go through that method rather than calling this one directly.</p>
     *
     * @return a new factory for the configured database
     */
    public static PostgreSQLDAOFactory fromEnvironment() {
        String url = envOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/animal_shelter");
        String user = envOrDefault("DB_USER", "postgres");
        String password = envOrDefault("DB_PASSWORD", "");
        return new PostgreSQLDAOFactory(new ConnectionProvider(url, user, password));
    }

    /**
     * Reads an environment variable, falling back to a default when it is missing or blank.
     *
     * @param name         name of the variable
     * @param defaultValue value used when the variable is not set
     * @return the value of the variable, or {@code defaultValue}
     */
    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    /**
     * Creates the PostgreSQL implementation of {@link UserDAO}.
     *
     * @return a new {@link UserDAOPostgreSQL} using this factory's connection provider
     */
    @Override
    protected UserDAO createUserDAO() {
        return new UserDAOPostgreSQL(connectionProvider);
    }
}
