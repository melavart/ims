package nl.utwente.ps.inventory.api.itemvar;

import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemVarDTO {

    private String name;

    private Set<Object> values;


}
