package nl.utwente.ps.inventory.api.user;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class UserDTO {

    private Integer id;

    private String email;

    private String universityId;
}
