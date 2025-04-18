package nl.utwente.ps.inventory.api.category;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class VariableDTO {
    private Integer id;
    @NotBlank(message = "Variable name cannot be empty")
    private String name;
    private VariableType type;

}
