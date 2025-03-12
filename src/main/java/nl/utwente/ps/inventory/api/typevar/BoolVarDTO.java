package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;
import lombok.*;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class BoolVarDTO extends TypeVarDTO<Boolean> {

    @JsonProperty("type")
    private final int type = VariableType.BOOL.getValue();

    public BoolVarDTO() {}

    public BoolVarDTO(@NonNull Boolean value) {
        super(value);
    }

    public BoolVarDTO(TypeVarIdDTO id, @NonNull Boolean value) {
        super(id, value);
    }
}
