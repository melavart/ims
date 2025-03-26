package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class DoubleVarDTO extends TypeVarDTO<Double> {

    @JsonProperty("type")
    private final int type = VariableType.DOUBLE.getValue();

    public DoubleVarDTO() {
    }

    public DoubleVarDTO(@NonNull Double value) {
        super(value);
    }

    public DoubleVarDTO(TypeVarIdDTO id, @NonNull Double value) {
        super(id, value);
    }

}
