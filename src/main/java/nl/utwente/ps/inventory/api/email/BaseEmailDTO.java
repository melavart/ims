package nl.utwente.ps.inventory.api.email;

import lombok.*;

@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor
public abstract class BaseEmailDTO {


    @NonNull
    private String to;

    @NonNull
    private String subject;

}
