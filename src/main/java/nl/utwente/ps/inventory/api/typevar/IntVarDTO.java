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
public class IntVarDTO extends TypeVarDTO<Integer> {

    @JsonProperty("type")
    private final int type = VariableType.INT.getValue();

    public IntVarDTO() {
    }

    public IntVarDTO(@NonNull Integer value) {
        super(value);
    }

    public IntVarDTO(TypeVarIdDTO id, @NonNull Integer value) {
        super(id, value);
    }

}
