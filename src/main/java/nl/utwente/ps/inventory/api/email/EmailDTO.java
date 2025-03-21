package nl.utwente.ps.inventory.api.email;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class EmailDTO extends BaseEmailDTO {


    @NonNull
    private String message;


    public EmailDTO(@NonNull String to, @NonNull String subject, @NonNull String message) {
        super(to, subject);
        this.message = message;
    }
}
