package app.security;

/** Defines password hashing and verification operations. */
public interface PasswordEncoder {

    /**
     * Hashes a password for storage.
     *
     * @param rawPassword the plain-text password
     * @return the hashed password
     */
    String hash(String rawPassword);

    /**
     * Checks a password against its stored hash.
     *
     * @param rawPassword the password entered by the user
     * @param hash the stored password hash
     * @return true if the password matches
     */
    boolean matches(String rawPassword, String hash);
}
