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
public class BoolVarDTO extends TypeVarDTO<Boolean> {

    @JsonProperty("type")
    private final int type = VariableType.BOOL.getValue();

    public BoolVarDTO() {
    }

    public BoolVarDTO(@NonNull Boolean value) {
        super(value);
    }

    public BoolVarDTO(TypeVarIdDTO id, @NonNull Boolean value) {
        super(id, value);
    }
}
