package nl.utwente.ps.inventory.api.role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.database.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleDTO {

    private Integer id;
    private String name;

    public static RoleDTO fromRole(Role role) {
        return new RoleDTO(role.getValue(), role.getName());
    }
}
