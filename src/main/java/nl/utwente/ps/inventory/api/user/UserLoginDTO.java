package nl.utwente.ps.inventory.api.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserLoginDTO {

    private String email;
    private String password;
}
