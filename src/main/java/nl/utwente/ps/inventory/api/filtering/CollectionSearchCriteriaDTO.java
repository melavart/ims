package nl.utwente.ps.inventory.api.filtering;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import nl.utwente.ps.inventory.database.ItemCollectionType;


@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CollectionSearchCriteriaDTO {
    private String name;
    private ItemCollectionType type;
    @PositiveOrZero(message = "The total quantity of an item cannot be negative")
    @Max(2147483647)
    private Integer totalQuantity;
    @PositiveOrZero(message = "The total quantity of an item cannot be negative")
    @Max(2147483647)
    private Integer availableQuantity;
    private String description;
    private String vendor;
    private String room;
    private String position;
}
