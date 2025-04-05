package nl.utwente.ps.inventory.api.damage;

import lombok.*;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.DamageCondition;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class ItemDamageDTO {
    private BorrowItem borrow;
    private String description;
    private DamageCondition damageCondition;
    private LocalDate reportedDate;
    private Integer quantity;
}
