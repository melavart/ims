package nl.utwente.ps.inventory.api.collection;

import java.util.Objects;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CollectionDTO {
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
    private Set<TypeVarDTO<?>> variables;
    private Set<ItemDTO> items;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CollectionDTO that = (CollectionDTO) o;

        return Objects.equals(id, that.id) &&
                Objects.equals(category, that.category) &&
                Objects.equals(name, that.name) &&
                Objects.equals(type, that.type) &&
                Objects.equals(totalQuantity, that.totalQuantity) &&
                Objects.equals(availableQuantity, that.availableQuantity) &&
                Objects.equals(description, that.description) &&
                Objects.equals(vendor, that.vendor) &&
                Objects.equals(room, that.room) &&
                Objects.equals(position, that.position) &&
                Objects.equals(variables, that.variables) &&
                Objects.equals(items, that.items);
    }
    @Override
    public int hashCode() {
        return super.hashCode();
    }
}