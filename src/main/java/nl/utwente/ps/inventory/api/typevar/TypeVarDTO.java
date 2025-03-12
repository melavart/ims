package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.*;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NONE,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BoolVarDTO.class, name = "0"),
        @JsonSubTypes.Type(value = IntVarDTO.class, name = "1"),
        @JsonSubTypes.Type(value = DoubleVarDTO.class, name = "2"),
        @JsonSubTypes.Type(value = StringVarDTO.class, name = "3")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@EqualsAndHashCode
abstract class TypeVarDTO<T> {

    private TypeVarIdDTO id;

    @NonNull
    private T value;

}
