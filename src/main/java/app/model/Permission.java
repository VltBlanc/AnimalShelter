package app.model;

/**
 * Elementary action that a {@link Role} may grant on the shelter data.
 *
 * <p>The constant names are stored as-is in the {@code role_permissions.permission}
 * column, so renaming a constant requires a data migration.</p>
 */
public enum Permission {
    /** Allows reading data. */
    VIEW,
    /** Allows creating new data. */
    ADD,
    /** Allows modifying existing data. */
    UPDATE,
    /** Allows deleting data. */
    DELETE
}
