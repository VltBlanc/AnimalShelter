package app.dto;

import app.model.Role;
import java.util.Set;
/**
 * Record for after the login sequence, contains everything necessary for the functionnement of the app
 * @author emie
 */
public record UserDTO(int id, String username,String fullname,Set<Role> roles) {
}
