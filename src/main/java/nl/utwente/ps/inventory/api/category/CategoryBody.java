package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryBody {

    private String name;

    private List<VariableBody> variables = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<VariableBody> getVariables() {
        return variables;
    }

    public void setVariables(List<VariableBody> variables) {
        this.variables = variables;
    }

    public Category createCategory() {
        return new Category(null, name, null);
    }
}
