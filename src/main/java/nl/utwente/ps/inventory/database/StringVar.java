package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
public class StringVar extends TypeVar<String> {

    @Column(name = "`value`", nullable = false)
    private String value;

    public StringVar() {
        super();
    }

    public StringVar(String value) {
        super();
        this.value = value;
    }

    public StringVar(TypeVarId id, ItemCollection item, Variable variable, String value) {
        super(id, item, variable);
        this.value = value;
    }

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, String value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }
}