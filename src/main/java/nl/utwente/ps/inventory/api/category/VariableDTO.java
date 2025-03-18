package nl.utwente.ps.inventory.api.category;

import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
public class VariableDTO {

    private Integer id;

    private String name;

    private VariableType type;

}
