package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDTO {

    private String name;

    private List<CategoryVariableDTO> variables = new ArrayList<>();

    public String getName() {
        return name;
    }

    public CategoryDTO(String name, List<CategoryVariableDTO> variables) {
        this.name = name;
        this.variables = variables;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<CategoryVariableDTO> getVariables() {
        return variables;
    }

    public void setVariables(List<CategoryVariableDTO> variables) {
        this.variables = variables;
    }

    public Category createCategory() {
        return new Category(null, name, null, null);
    }
}
