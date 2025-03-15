package nl.utwente.ps.inventory.api.collection;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.ItemCollectionType;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BaseCollectionDTO {
    private Integer id;
    private Category category;
    private String name;
    private ItemCollectionType type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }
    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
