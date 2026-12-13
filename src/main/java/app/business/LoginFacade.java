package app.business;

import app.business.exception.AuthenticationException;
import app.dto.LoginRequest;
import app.dto.UserDTO;
import app.model.User;

/**
 * Provides the login entry point for the UI.
 */
public class LoginFacade {

    private final AuthenticationManager manager;
    private final UserMapper mapper;

    /**
     * @param manager the authentication service
     * @param mapper converts users to DTOs
     */
    public LoginFacade(AuthenticationManager manager, UserMapper mapper) {
        this.manager = manager;
        this.mapper = mapper;
    }

    /**
     * @param request the credentials submitted by the UI
     * @return the authenticated user's data
     * @throws AuthenticationException if authentication is refused
     */
    public UserDTO login(LoginRequest request) throws AuthenticationException {
        User user = manager.authenticate(request.username(), request.password());
        return mapper.toDTO(user);
    }
}