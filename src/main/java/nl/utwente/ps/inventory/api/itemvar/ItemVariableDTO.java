package nl.utwente.ps.inventory.api.itemvar;

import nl.utwente.ps.inventory.database.Variable;
import nl.utwente.ps.inventory.database.VariableType;

public class ItemVariableDTO {

    private Integer id;
    private String name;
    private VariableType type;
    private Integer categoryId;

    public ItemVariableDTO(Variable variable) {
        this.id = variable.getId();
        this.name = variable.getName();
        this.type = variable.getType();
        this.categoryId = variable.getCategory().getId();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
}
