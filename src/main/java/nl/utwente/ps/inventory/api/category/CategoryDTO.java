package nl.utwente.ps.inventory.api.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@NoArgsConstructor
@ToString(callSuper = true)
public class CategoryDTO extends BaseCategoryDTO {

    @NotNull
    private List<VariableDTO> variables = new ArrayList<>();

    public CategoryDTO(Integer id, @NotBlank String name, @NotNull List<VariableDTO> variables) {
        super(id, name);
        this.variables = variables;
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
