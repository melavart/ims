package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoubleVarDTO extends TypeVarDTO<Double> {

    @JsonProperty("type")
    private final int type = VariableType.DOUBLE.getValue();
}
