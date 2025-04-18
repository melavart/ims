package nl.utwente.ps.inventory.api.damage;

import lombok.*;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ItemDamageDTO extends BaseItemDamageDTO {
    private BorrowItemDTO borrow;
}
