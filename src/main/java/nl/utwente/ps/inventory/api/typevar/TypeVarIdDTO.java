package nl.utwente.ps.inventory.api.typevar;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TypeVarIdDTO {

    @NotNull
    private Integer itemId;

    @NotNull
    private Integer variableId;


}
