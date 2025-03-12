package nl.utwente.ps.inventory.api.typevar;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonTypeIdResolver;
import lombok.*;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.CUSTOM,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type"
)
@JsonTypeIdResolver(TypeVarTypeIdResolver.class)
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
public abstract class TypeVarDTO<T> {

    private TypeVarIdDTO id;

    @NonNull
    private T value;

    @JsonIgnore
    public abstract int getType();
}
