package nl.utwente.ps.inventory.api.user;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.Role;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class UserDTO {

    private Integer id;

    private Role role;

    private String firstName;

    private String lastName;

    @Email
    private String email;

    private String universityId;

    /**
     * Get the full name of the user
     *
     * @return {firstName} {lastName}
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }


}
