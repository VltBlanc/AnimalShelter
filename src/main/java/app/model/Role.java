package app.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * Named set of {@link Permission}s that can be granted to a {@link User}.
 *
 * <p>Two roles are considered equal when they have the same {@code name}, because the
 * name is the business key of a role (it is {@code UNIQUE} in the database), whereas the
 * {@code id} is only a technical key that may not be known yet.</p>
 */
public class Role {

    private int id;
    private String name;
    private Permission[] permissions = new Permission[0];

    /**
     * Creates an empty role, with id {@code 0}, no name and no permission.
     */
    public Role() {
    }

    /**
     * Creates a fully initialised role.
     *
     * @param id          technical identifier of the role in the database
     * @param name        unique name of the role, for example {@code "ADMIN"}
     * @param permissions permissions granted by the role; {@code null} is treated as none
     */
    public Role(int id, String name, Permission[] permissions) {
        this.id = id;
        this.name = name;
        setPermissions(permissions);
    }

    /**
     * Returns the technical identifier of the role.
     *
     * @return the role id, {@code 0} if not set
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the technical identifier of the role.
     *
     * @param id the role id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the unique name of the role.
     *
     * @return the role name, possibly {@code null} if not set
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the unique name of the role.
     *
     * @param name the role name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a copy of the permissions granted by the role.
     * Modifying the returned array does not affect the role.
     *
     * @return a new array holding the permissions, never {@code null}
     */
    public Permission[] getPermissions() {
        return permissions.clone();
    }

    /**
     * Replaces the permissions granted by the role. The array is copied.
     *
     * @param permissions the new permissions; {@code null} is treated as none
     */
    public void setPermissions(Permission[] permissions) {
        this.permissions = permissions == null ? new Permission[0] : permissions.clone();
    }

    /**
     * Compares this role with another object, using the role name as business key.
     *
     * @param o the object to compare with
     * @return {@code true} if {@code o} is a role with the same name
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Role other)) {
            return false;
        }
        return Objects.equals(name, other.name);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of the role name
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    /**
     * Returns a human-readable description of the role.
     *
     * @return a string containing the id, name and permissions
     */
    @Override
    public String toString() {
        return "Role{id=" + id + ", name='" + name + "', permissions=" + Arrays.toString(permissions) + '}';
    }
}
