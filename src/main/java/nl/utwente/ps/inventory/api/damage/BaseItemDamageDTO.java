package nl.utwente.ps.inventory.api.damage;

import lombok.*;
import nl.utwente.ps.inventory.database.DamageCondition;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public abstract class BaseItemDamageDTO {
    private Integer id;
    private String description;
    private DamageCondition damageCondition;
    private Long reportedDate;
    private Integer quantity;
}

