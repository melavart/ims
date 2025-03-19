package nl.utwente.ps.inventory.api.collection;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import lombok.*;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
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
    private List<TypeVarDTO<?>> variables;
    private List<ItemDTO> items;
}