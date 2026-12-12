package app.dto;

import app.model.Role;
import java.util.Set;

public record UserDTO(int id, String username,String fullname,Set<Role> roles) {
}
