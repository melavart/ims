package nl.utwente.ps.inventory.api.email;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EmailDTO extends BaseEmailDTO {


    @NonNull
    private String message;

    public EmailDTO(@NonNull Integer userId, @NonNull String subject, @NonNull String message) {
        super(userId, subject);
        this.message = message;
    }
}
