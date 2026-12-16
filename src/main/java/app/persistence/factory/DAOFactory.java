package app.persistence.factory;

import app.business.LoginFacade;
import app.persistence.dao.UserDAO;
import app.persistence.postgresql.PostgreSQLDAOFactory;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Abstract Factory giving access to the DAOs of one storage technology.
 *
 * <p>The static method {@link #getDAOFactory(Type)} is the single entry point: it creates
 * the concrete factory matching the requested technology (for example
 * {@link PostgreSQLDAOFactory}). The business layer only knows this class and the DAO
 * interfaces, so the technology can be swapped by changing the {@link Type} only.</p>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * DAOFactory factory = DAOFactory.getDAOFactory(DAOFactory.Type.POSTGRESQL);
 * UserDAO userDAO = factory.getUserDAO();
 * }</pre>
 *
 * <p><b>Single instances:</b> {@link #getDAOFactory(Type)} returns the same factory for a
 * given type on every call, and each factory hands out a single {@link UserDAO} instance,
 * created lazily on the first call to {@link #getUserDAO()}. Both methods are
 * {@code synchronized} so that two threads cannot create two instances.</p>
 *
 * <p><b>Why {@link #createUserDAO()} is not called in the constructor:</b> when the
 * constructor of this class runs, the subclass constructor has not run yet, so the
 * subclass fields (such as its connection provider) are still {@code null}. Calling an
 * overridable method from here would therefore build a DAO from uninitialised state.</p>
 */
public abstract class DAOFactory {

    /** Storage technologies for which a concrete factory exists. */
    public enum Type {
        /** PostgreSQL database, configured through environment variables. */
        POSTGRESQL
    }

    /** The concrete factories already created, one per type. */
    private static final Map<Type, DAOFactory> FACTORIES = new EnumMap<>(Type.class);

    /** The unique UserDAO of this factory, created on first use. */
    private UserDAO userDAO;

    /**
     * Returns the facade to use with the factory
     */
    public abstract LoginFacade getFacade();


    /**
     * Returns the concrete factory for the given technology, creating it on the first call.
     *
     * @param type the storage technology, must not be {@code null}
     * @return the same factory instance on every call with the same type
     * @throws NullPointerException if {@code type} is {@code null}
     */
    public static synchronized DAOFactory getDAOFactory(Type type) {
        Objects.requireNonNull(type, "type must not be null");
        return FACTORIES.computeIfAbsent(type, DAOFactory::createFactory);
    }

    /**
     * Creates the concrete factory of a technology. Add a case here for each new technology.
     *
     * @param type the storage technology
     * @return a new concrete factory
     */
    private static DAOFactory createFactory(Type type) {
        return switch (type) {
            case POSTGRESQL -> PostgreSQLDAOFactory.fromEnvironment();
        };
    }

    /**
     * Returns the unique {@link UserDAO} of this factory, creating it on the first call.
     *
     * @return the same {@link UserDAO} instance on every call, never {@code null}
     * @throws IllegalStateException if {@link #createUserDAO()} returns {@code null}
     */
    public synchronized UserDAO getUserDAO() {
        if (userDAO == null) {
            UserDAO created = createUserDAO();
            if (created == null) {
                throw new IllegalStateException(getClass().getName() + ".createUserDAO() returned null");
            }
            userDAO = created;
        }
        return userDAO;
    }

    /**
     * Creates a new {@link UserDAO} for the technology of this factory.
     * Called at most once per factory, by {@link #getUserDAO()}.
     *
     * @return a new, non-{@code null} {@link UserDAO}
     */
    protected abstract UserDAO createUserDAO();
    // In the future, if more DAOs are added, add abstract methods here:
    // public synchronized XxxDAO getXxxDAO() { ... }
    // protected abstract XxxDAO createXxxDAO();
}
