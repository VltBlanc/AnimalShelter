package app.dto;
/**
 * Record for the login sequence, goes from loginController to loginFacade
 * @author emie
 */
public record LoginRequest(String username, String password) {
    public LoginRequest {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username required");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("password required");
        }
    }
}
