package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@ToString
public class CollectionVarDTO {
    private String name;
    private TypeVarDTO<?> value;
    public CollectionVarDTO(String name, TypeVarDTO<?> value) {
        this.name = name;
        this.value = value;

    }
}
