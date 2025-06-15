package nl.utwente.ps.inventory.api.damage;


import lombok.*;
import nl.utwente.ps.inventory.database.DamageCondition;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CreateItemDamageDTO extends BaseItemDamageDTO {
    private Integer borrowId;

    public CreateItemDamageDTO(Integer id, String description, DamageCondition damageCondition, Long reportedDate, Integer quantity, Integer borrowId) {
        super(id, description, damageCondition, reportedDate, quantity);
        this.borrowId = borrowId;
    }
}
