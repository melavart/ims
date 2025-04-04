package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "StringVar")
@NoArgsConstructor
public class StringVar extends TypeVar<String> {

    @Column(name = "var_value", nullable = false)
    private String value;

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