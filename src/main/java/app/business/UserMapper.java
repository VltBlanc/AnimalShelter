package app.business;

import app.dto.UserDTO;
import app.model.User;

import java.util.Set;

/**
 * Converts a user to a DTO without exposing the password hash.
 */
public class UserMapper {

    /**
     * Copies the user ID, names and role membership into a {@link UserDTO}.
     *
     * @param user the authenticated user
     * @return the user data needed by the UI
     */
    public UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                Set.copyOf(user.getRoles())
        );
    }
}
