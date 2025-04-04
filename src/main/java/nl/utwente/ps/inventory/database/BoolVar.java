package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "BoolVar")
@NoArgsConstructor
public class BoolVar extends TypeVar<Boolean> {

    @Column(name = "var_value", nullable = false)
    private Boolean value;

    public BoolVar(Boolean value) {
        super();
        this.value = value;
    }

    public BoolVar(TypeVarId id, ItemCollection item, Variable variable, Boolean value) {
        super(id, item, variable);
        this.value = value;
    }

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, Boolean value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }

}