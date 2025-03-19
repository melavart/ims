package nl.utwente.ps.inventory.api.category;

import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@NoArgsConstructor
@ToString(callSuper = true)
public class CategoryDTO extends BaseCategoryDTO {

    @NonNull
    private List<VariableDTO> variables = new ArrayList<>();

    public CategoryDTO(Integer id, @NonNull String name, @NonNull List<VariableDTO> variables) {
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
