package nl.utwente.ps.inventory.api.user;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.api.role.RoleDTO;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class UserDTO {

    private Integer id;

    private RoleDTO role;

    private String firstName;

    private String lastName;

    private String email;

    private String universityId;




}
