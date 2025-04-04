package nl.utwente.ps.inventory.database;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "DoubleVar")
@NoArgsConstructor
public class DoubleVar extends TypeVar<Double> {

    @Column(name = "var_value", nullable = false)
    private Double value;

    public DoubleVar(Double value) {
        super();
        this.value = value;
    }

    public DoubleVar(TypeVarId id, ItemCollection item, Variable variable, Double value) {
        super(id, item, variable);
        this.value = value;
    }

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, Double value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }


}