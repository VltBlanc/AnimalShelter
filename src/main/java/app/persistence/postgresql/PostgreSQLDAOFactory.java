package app.persistence.postgresql;

import app.persistence.dao.UserDAO;
import app.persistence.factory.DAOFactory;

import java.util.Objects;

/**
 * Concrete {@link DAOFactory} producing DAOs backed by a PostgreSQL database.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * DAOFactory factory = new PostgreSQLDAOFactory(new ConnectionProvider(url, user, password));
 * UserDAO userDAO = factory.getUserDAO();
 * }</pre>
 */
public class PostgreSQLDAOFactory extends DAOFactory {

    private final ConnectionProvider connectionProvider;

    /**
     * Creates a factory whose DAOs use the given connection provider.
     *
     * @param connectionProvider source of database connections, must not be {@code null}
     * @throws NullPointerException if {@code connectionProvider} is {@code null}
     */
    public PostgreSQLDAOFactory(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider must not be null");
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
