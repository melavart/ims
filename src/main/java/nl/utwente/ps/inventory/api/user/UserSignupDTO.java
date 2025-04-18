package nl.utwente.ps.inventory.api.user;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class UserSignupDTO {
    private String email;
    private String universityId;
    private String firstName;
    private String lastName;
    private String password;
}
