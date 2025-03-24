package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemStatus;

import java.util.Objects;


/**
 * Data transfer object for one piece of hardware. Contains the identifier of the item in the database,
 * the collection the item is part of, its condition and status.
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@EqualsAndHashCode
public class ItemDTO {
    private Integer id;
    private CollectionDTO itemCollection;
    private ItemCondition condition;
    private ItemStatus status;
}


