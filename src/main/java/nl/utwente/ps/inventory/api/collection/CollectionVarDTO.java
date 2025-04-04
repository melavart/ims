package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;

@Getter
@Setter
@ToString
public class CollectionVarDTO {
    private String name;
    private TypeVarDTO<?> typeVar;
    public CollectionVarDTO(String name, TypeVarDTO<?> value) {
        this.name = name;
        this.typeVar = value;

    }
}
