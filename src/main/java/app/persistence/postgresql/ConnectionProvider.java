package app.persistence.postgresql;

import app.persistence.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Opens JDBC connections to a PostgreSQL database.
 *
 * <p>The connection settings are supplied by the caller (read from a configuration file or
 * environment variables, for instance): no credential is ever hard-coded in this class.
 * Each call to {@link #getConnection()} opens a new connection that the caller must close,
 * ideally with try-with-resources.</p>
 */
public class ConnectionProvider {

    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates a provider for the given database.
     *
     * @param url      JDBC URL, for example {@code jdbc:postgresql://localhost:5432/animal_shelter}
     * @param user     database user name
     * @param password database password
     * @throws NullPointerException if {@code url} is {@code null}
     */
    public ConnectionProvider(String url, String user, String password) {
        this.url = Objects.requireNonNull(url, "url must not be null");
        this.user = user;
        this.password = password;
    }

    /**
     * Opens a new connection to the database. The caller is responsible for closing it.
     *
     * @return a new open {@link Connection}
     * @throws DataAccessException if the connection cannot be opened
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            // The URL is not included in the message on purpose: it may contain credentials.
            throw new DataAccessException("Unable to open a database connection", e);
        }
    }
}
