package nl.utwente.ps.inventory.api.email;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class BaseEmailDTO {

    private Integer userId;

    private String subject;

}
