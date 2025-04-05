package nl.utwente.ps.inventory.api.damage;

import lombok.*;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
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
    private BorrowItemDTO borrow;
    private String description;
    private DamageCondition damageCondition;
    private Long reportedDate;
    private Integer quantity;
}
