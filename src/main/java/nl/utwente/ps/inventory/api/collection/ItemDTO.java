package nl.utwente.ps.inventory.api.collection;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemStatus;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class ItemDTO {
    private Integer id;
    private CollectionDTO itemCollection;
    private ItemCondition condition;
    private ItemStatus status;
}


