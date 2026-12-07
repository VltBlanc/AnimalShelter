package app.persistence.factory;

import app.persistence.dao.UserDAO;

/**
 * Abstract Factory giving access to the DAOs of one storage technology.
 *
 * <p>Each concrete subclass (for example {@code PostgreSQLDAOFactory}) creates the DAOs
 * for its technology. The business layer only knows this class and the DAO interfaces,
 * so the technology can be swapped without changing business code.</p>
 *
 * <p><b>Singleton per factory:</b> each factory hands out a single {@link UserDAO} instance.
 * It is created lazily on the first call to {@link #getUserDAO()}, then the same instance
 * is returned on every later call. The method is {@code synchronized} so that two threads
 * calling it at the same time cannot create two instances.</p>
 *
 * <p><b>Why {@link #createUserDAO()} is not called in the constructor:</b> when the
 * constructor of this class runs, the subclass constructor has not run yet, so the
 * subclass fields (such as its connection provider) are still {@code null}. Calling an
 * overridable method from here would therefore build a DAO from uninitialised state.
 * Lazy creation in {@link #getUserDAO()} avoids this problem and also avoids creating
 * DAOs that are never used.</p>
 */
public abstract class DAOFactory {

    /** The unique UserDAO of this factory, created on first use. */
    private UserDAO userDAO;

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
}
