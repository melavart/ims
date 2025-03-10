package nl.utwente.ps.inventory.api.collection;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.api.category.CategoryVariableDTO;
import nl.utwente.ps.inventory.api.itemvar.ItemVariableDTO;
import nl.utwente.ps.inventory.database.*;

@Getter
@Setter
@AllArgsConstructor
public class CollectionsDTO {
    private String name;
    /**
     * Required.
     */
    private Category category;
    private Set<TypeVar<?>> variables;
    /**
     * Required.
     */
    private Integer type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;
    private Set<Item> items;

    private CollectionsDTO convertToDTO(ItemCollection collection) {
        Set<ItemDTO> item = new HashSet<>();
        Set<TypeVar<?>> vars = new HashSet<>();

       return new CollectionsDTO(collection.getName(), collection.getCategory(), vars , collection.getType(), collection.getTotalQuantity(), collection.getAvailableQuantity(), collection.getDescription(), collection.getVendor(), collection.getRoom(), collection.getPosition(), item);
    }
}