package nl.utwente.ps.inventory.api.email;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseEmailDTO {

    private Integer userId;

    private String subject;

}
