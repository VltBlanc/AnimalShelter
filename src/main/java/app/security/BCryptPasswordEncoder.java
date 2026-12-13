package app.security;

/**
 * Hashes passwords with BCrypt using a fresh salt for each hash.
 */
public final class BCryptPasswordEncoder implements PasswordEncoder {

    /** Spring Security implementation used for hashing and verification. */
    private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder delegate =
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

    @Override
    public String hash(String rawPassword) {
        return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hash) {
        return delegate.matches(rawPassword, hash);
    }
}
