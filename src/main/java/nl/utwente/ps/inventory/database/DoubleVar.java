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
public class DoubleVar extends TypeVar<Double> {

    @Column(name = "value", nullable = false)
    private Double value;

    public DoubleVar() {
        super();
    }

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, Double value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }


}