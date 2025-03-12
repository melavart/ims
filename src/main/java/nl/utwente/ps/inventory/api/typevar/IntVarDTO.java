package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class IntVarDTO extends TypeVarDTO<Integer> {

    @JsonProperty("type")
    private final int type = VariableType.INT.getValue();
}
