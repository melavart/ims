package nl.utwente.ps.inventory.api.collection;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.ItemCollectionType;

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
public class CollectionDTO {
    private Integer id;
    @NotBlank(message = "Name of collection cannot be empty")
    private String name;
    @Valid
    @NotNull(message = "Please a provide a non-null category")
    private BaseCategoryDTO category;
    private ItemCollectionType type;
    @PositiveOrZero(message = "The total quantity of an item cannot be negative")
    @Max(value = 2147483647, message = "The value of available items is too high. Please provide a value lower than 2147483647")
    private Integer totalQuantity;
    @PositiveOrZero(message = "The available quantity of an item cannot be negative")
    @Max(value = 2147483647, message = "The value of available items is too high. Please provide a value lower than 2147483647")
    private Integer availableQuantity;
    private ProjectDTO project;
    private String description;
    private String vendor;
    private String room;
    private String position;
    private Set<CollectionVarDTO> variables;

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
    public CollectionDTO(String name, BaseCategoryDTO category, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, ProjectDTO project,  String description, String vendor, String room, String position, Set<CollectionVarDTO> variables) {
        this.name = name;
        this.category = category;
        this.type = type;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.project = project;
        this.description = description;
        this.vendor = vendor;
        this.room = room;
        this.position = position;
        this.variables = variables;
    }

}