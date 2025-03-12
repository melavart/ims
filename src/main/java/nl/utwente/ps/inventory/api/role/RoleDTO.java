package nl.utwente.ps.inventory.api.role;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleDTO {
    private String name;
    private int permissions;
}
