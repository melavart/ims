package nl.utwente.ps.inventory.api.itemvar;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class ItemVarDTO {

    private String name;

    private Set<Object> values;


}
