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
@EqualsAndHashCode(callSuper = true)
public class CollectionDTO extends BaseCollectionDTO {

    @Valid
    @NotNull(message = "Please a provide a non-null category")
    private BaseCategoryDTO category;
    @Valid
    private ProjectDTO project;

    /**
     * Constructor with required parameters
     *
     * @param id  id of the collection
     * @param name              name of the collection
     * @param category          category of the collection
     * @param type              type of collection (BULK or UNIQUE)
     * @param totalQuantity     total number of items in the collection
     * @param availableQuantity number of available items in the collection
     * @param description the description for the collection
     * @param vendor the vendor of the collection
     * @param room the room where the collection is located
     * @param position the exact position of the collection in the room
     */
    public CollectionDTO(Integer id, String name, BaseCategoryDTO category, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, ProjectDTO project, String description, String vendor, String room, String position) {
        super(id, name, type, totalQuantity, availableQuantity, description, vendor, room, position);
        this.category = category;
        this.project = project;
    }

}