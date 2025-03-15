package nl.utwente.ps.inventory.api.collection;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemStatus;

import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
public class ItemDTO {
    private Integer id;
    private CollectionDTO itemCollection;
    private ItemCondition condition;
    private ItemStatus status;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true; // Same reference check
        if (o == null || getClass() != o.getClass()) return false; // Null or different class

        ItemDTO that = (ItemDTO) o;

        return Objects.equals(id, that.id) &&
                Objects.equals(itemCollection, that.itemCollection) &&
                condition == that.condition &&
                status == that.status;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}


