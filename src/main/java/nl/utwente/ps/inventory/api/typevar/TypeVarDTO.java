package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NONE,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BoolVarDTO.class, name = "0"), // BoolVar
        @JsonSubTypes.Type(value = IntVarDTO.class, name = "1"),
        @JsonSubTypes.Type(value = DoubleVarDTO.class, name = "2"),
        @JsonSubTypes.Type(value = StringVarDTO.class, name = "3")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
abstract class TypeVarDTO<T> {

    private T value;

}
