package nl.utwente.ps.inventory.api.collection;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemStatus;

@Getter
@Setter
@AllArgsConstructor
public class ItemDTO {
    private Integer id;
    private CollectionDTO itemCollection;
    private ItemCondition condition;
    private ItemStatus status;
}
