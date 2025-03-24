package nl.utwente.ps.inventory.api.email;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.api.user.UserDTO;

@Getter
@Setter
@NoArgsConstructor
public class EmailDTO extends BaseEmailDTO {


    @NonNull
    private String message;

    public EmailDTO(@NonNull Integer userId, @NonNull String subject, @NonNull String message) {
        super(userId, subject);
        this.message = message;
    }
}
