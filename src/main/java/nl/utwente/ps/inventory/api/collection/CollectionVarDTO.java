package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import org.hibernate.annotations.processing.Pattern;

import java.util.HashSet;
import java.util.Set;

/**
 * The Data Transfer Object for the collection of hardware items.
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CollectionVarDTO {
    private Integer id;
    private String name;
    private BaseCategoryDTO category;
    private ItemCollectionType type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;
    private Set<VariableDTO> variables;

    /**
     * Constructor with required parameters
     * @param name name of the collection
     * @param category category of the collection
     * @param type type of collection (BULK or UNIQUE)
     * @param totalQuantity total number of items in the collection
     * @param availableQuantity number of available items in the collection
     * @param description the description for the collection
     * @param vendor the vendor of the collection
     * @param room the room where the collection is located
     * @param position the exact position of the collection in the room
     * @param variables the set of variables for thiS collection
     */
    public CollectionVarDTO(String name, BaseCategoryDTO category, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, String description, String vendor, String room, String position, Set<VariableDTO> variables) {
        this.name = name;
        this.category = category;
        this.type = type;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.description = description;
        this.vendor = vendor;
        this.room = room;
        this.position = position;
        this.variables = variables;
    }

}