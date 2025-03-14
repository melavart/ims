package nl.utwente.ps.inventory.api.collection;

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
    private String name;
    private Category category;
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
        return super.equals(o);
    }
    @Override
    public int hashCode() {
        return super.hashCode();
    }
}