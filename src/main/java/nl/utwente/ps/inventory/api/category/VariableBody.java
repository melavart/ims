package nl.utwente.ps.inventory.api.category;

import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.database.Variable;

public class VariableBody {

    private String name;
    private Integer type;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * Create a new variable from the body data
     */
    public Variable createVariable(Category category) {
        return new Variable(null, name, category, type);
    }
}
