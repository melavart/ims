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
public class StringVarDTO extends TypeVarDTO<String> {

    @JsonProperty("type")
    private final int type = VariableType.STRING.getValue();

    public StringVarDTO() {
    }

    public StringVarDTO(@NonNull String value) {
        super(value);
    }

    public StringVarDTO(TypeVarIdDTO id, @NonNull String value) {
        super(id, value);
    }
}
