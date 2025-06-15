package nl.utwente.ps.inventory.api.damage;

import lombok.*;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.DamageCondition;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ItemDamageDTO extends BaseItemDamageDTO {
    private BorrowItemDTO borrow;

    public ItemDamageDTO(Integer id, BorrowItemDTO borrow, String description, DamageCondition damageCondition, Long reportedDate, Integer quantity) {
        super(id, description, damageCondition, reportedDate, quantity);
        this.borrow = borrow;
    }
}
