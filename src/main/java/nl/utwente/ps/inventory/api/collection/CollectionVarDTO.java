package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@ToString
public class CollectionVarDTO extends VariableDTO {
    private TypeVarDTO<?> value;
    public CollectionVarDTO(Integer id, String name, VariableType type, TypeVarDTO<?> value) {
        super(id, name, type);
        this.value = value;

    }
}
