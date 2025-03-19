package nl.utwente.ps.inventory.api.collection;

import lombok.*;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.database.ItemCollectionType;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CollectionDTO {
    private Integer id;
    private String name;
    private BaseCategoryDTO category;
    private ItemCollectionType type;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;

    public CollectionDTO(String name, BaseCategoryDTO category, ItemCollectionType type, Integer totalQuantity, Integer availableQuantity, String description, String vendor, String room, String position) {
        this.name = name;
        this.category = category;
        this.type = type;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.description = description;
        this.vendor = vendor;
        this.room = room;
        this.position = position;
    }

}