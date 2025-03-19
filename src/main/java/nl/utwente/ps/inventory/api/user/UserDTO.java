package nl.utwente.ps.inventory.api.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDTO {

    private Integer id;

    private String email;

    private String universityId;
}
