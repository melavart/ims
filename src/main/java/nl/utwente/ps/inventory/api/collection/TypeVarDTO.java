package nl.utwente.ps.inventory.api.collection;

import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.api.itemvar.ItemVariableDTO;

@Getter
@Setter
public class TypeVarDTO<T> {

    private ItemDTO item;
    private ItemVariableDTO itemVariable;



}
