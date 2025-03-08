package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.database.VariableType;

public class CategoryVariableDTO {

    private String name;
    private VariableType type;

    public CategoryVariableDTO(String name, VariableType type) {
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VariableType getType() {
        return type;
    }

    public void setType(VariableType type) {
        this.type = type;
    }

    /**
     * Create a new variable from the body data
     */
    public Variable createVariable(Category category) {
        return new Variable(null, name, category, type);
    }
}
