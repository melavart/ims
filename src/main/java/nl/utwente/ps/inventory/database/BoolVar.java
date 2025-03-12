package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@Entity
public class BoolVar extends TypeVar<Boolean> {

    @Column(name = "value", nullable = false)
    private Boolean value;

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, Boolean value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }

}