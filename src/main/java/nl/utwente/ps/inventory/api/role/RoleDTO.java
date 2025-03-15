package nl.utwente.ps.inventory.api.role;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class RoleDTO {
    private Integer id;
    private String name;
    private Integer permissions;
}
