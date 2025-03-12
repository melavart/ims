package nl.utwente.ps.inventory.api.typevar;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TypeVarIdDTO {

    @NonNull
    private Integer itemId;

    @NonNull
    private Integer variableId;


}
