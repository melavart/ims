package nl.utwente.ps.inventory.api.collection;

import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class CollectionVarDTO {
    @NotBlank(message = "Name cannot be empty")
    private String name;
    private TypeVarDTO<?> typeVar;

    public CollectionVarDTO(String name, TypeVarDTO<?> typeVar) {
        this.name = name;
        this.typeVar = typeVar;

    }
}
