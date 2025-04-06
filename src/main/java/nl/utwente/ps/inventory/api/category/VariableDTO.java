package nl.utwente.ps.inventory.api.category;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import nl.utwente.ps.inventory.database.VariableType;

@Getter
@Setter
@AllArgsConstructor
public class VariableDTO {
    private Integer id;
    @NotBlank(message = "Variable name cannot be empty")
    private String name;
    private VariableType type;

}
