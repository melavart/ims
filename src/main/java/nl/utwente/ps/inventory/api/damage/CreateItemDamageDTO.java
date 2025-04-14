package nl.utwente.ps.inventory.api.damage;


import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CreateItemDamageDTO extends BaseItemDamageDTO {
    private Integer borrowId;
}
