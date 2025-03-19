package nl.utwente.ps.inventory.api.collection;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.*;

@Getter
@Setter
@AllArgsConstructor
public class CollectionDTO {
    private Integer id;
    private String name;
    private BaseCategoryDTO category;
    private Set<TypeVarDTO<?>> variables;
    private ItemCollectionType type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;
    private Set<ItemDTO> items;

    public CollectionDTO(String name, BaseCategoryDTO category, Set<TypeVarDTO<?>> variables, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, String description, String vendor, String room, String position, Set<ItemDTO> items) {
        this.name = name;
        this.category = category;
        this.variables = variables;
        this.type = type;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.description = description;
        this.vendor = vendor;
        this.room = room;
        this.position = position;
        this.items = items;
    }

}