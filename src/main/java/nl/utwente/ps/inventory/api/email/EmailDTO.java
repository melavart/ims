package nl.utwente.ps.inventory.api.email;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EmailDTO extends BaseEmailDTO {


    @NonNull
    private String message;

}
