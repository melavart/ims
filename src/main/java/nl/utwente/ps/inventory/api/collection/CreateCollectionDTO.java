package nl.utwente.ps.inventory.api.collection;

import jakarta.validation.constraints.Positive;
import lombok.*;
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
public class CreateCollectionDTO extends BaseCollectionDTO {

    @Positive
    private Integer categoryId;
    private Integer projectId;

    private Set<CollectionVarDTO> variables;

    /**
     * Constructor with required parameters
     *
     * @param name              name of the collection
     * @param categoryId        identifier of category of the collection
     * @param type              type of collection (BULK or UNIQUE)
     * @param totalQuantity     total number of items in the collection
     * @param availableQuantity number of available items in the collection
     * @param description       the description for the collection
     * @param vendor            the vendor of the collection
     * @param room              the room where the collection is located
     * @param position          the exact position of the collection in the room
     * @param variables         the set of variables for thiS collection
     */
    public CreateCollectionDTO(String name, Integer categoryId, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, Integer projectId, String description, String vendor, String room, String position, Set<CollectionVarDTO> variables) {
        super(name, type, totalQuantity, availableQuantity, description, vendor, room, position);
        this.categoryId = categoryId;
        this.projectId = projectId;
        this.variables = variables;
    }

}
