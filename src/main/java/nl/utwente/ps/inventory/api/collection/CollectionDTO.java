package nl.utwente.ps.inventory.api.collection;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.*;

@Getter
@Setter
@AllArgsConstructor
public class CollectionDTO {
    private String name;
    private Category category;
    private Set<TypeVarDTO<?>> variables;
    private ItemCollectionType type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;
    private Set<ItemDTO> items;


}