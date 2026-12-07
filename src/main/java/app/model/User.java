package app.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Application user who can log in and who holds one or more {@link Role}s.
 *
 * <p>Only the BCrypt hash of the password is kept, never the clear-text password.
 * For safety, {@link #toString()} never includes the password hash.</p>
 *
 * <p>Two users are considered equal when they have the same {@code username}, because
 * the username is the business key of a user ({@code UNIQUE} in the database).</p>
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private Set<Role> roles = new HashSet<>();

    /**
     * Creates an empty user, with id {@code 0} and no role.
     */
    public User() {
    }

    /**
     * Creates a fully initialised user.
     *
     * @param id           technical identifier of the user in the database
     * @param username     unique login name
     * @param passwordHash BCrypt hash of the password
     * @param fullName     display name of the user
     * @param roles        roles of the user; {@code null} is treated as none
     */
    public User(int id, String username, String passwordHash, String fullName, Set<Role> roles) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        setRoles(roles);
    }

    /**
     * Returns the technical identifier of the user.
     *
     * @return the user id, {@code 0} if the user has not been saved yet
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the technical identifier of the user.
     *
     * @param id the user id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the unique login name.
     *
     * @return the username, possibly {@code null} if not set
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the unique login name.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the BCrypt hash of the password.
     *
     * @return the password hash, possibly {@code null} if not set
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the BCrypt hash of the password. Never pass a clear-text password here.
     *
     * @param passwordHash the password hash
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Returns the display name of the user.
     *
     * @return the full name, possibly {@code null}
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the display name of the user.
     *
     * @param fullName the full name
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the e-mail address of the user.
     *
     * @return the e-mail address, possibly {@code null}
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the e-mail address of the user.
     *
     * @param email the e-mail address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns a read-only view of the roles of the user.
     *
     * @return an unmodifiable set of roles, never {@code null}
     */
    public Set<Role> getRoles() {
        return Collections.unmodifiableSet(roles);
    }

    /**
     * Replaces the roles of the user. The given set is copied.
     *
     * @param roles the new roles; {@code null} is treated as none
     */
    public void setRoles(Set<Role> roles) {
        this.roles = roles == null ? new HashSet<>() : new HashSet<>(roles);
    }

    /**
     * Compares this user with another object, using the username as business key.
     *
     * @param o the object to compare with
     * @return {@code true} if {@code o} is a user with the same username
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User other)) {
            return false;
        }
        return Objects.equals(username, other.username);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of the username
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(username);
    }

    /**
     * Returns a human-readable description of the user.
     * The password hash is deliberately left out.
     *
     * @return a string containing the id, username, full name and roles
     */
    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', fullName='" + fullName
                + "', roles=" + roles + '}';
    }
}
