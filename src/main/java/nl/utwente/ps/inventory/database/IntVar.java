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
@Table(name = "IntVar")
@NoArgsConstructor
public class IntVar extends TypeVar<Integer> {

    @Column(name = "var_value", nullable = false)
    private Integer value;


    public IntVar(Integer value) {
        super();
        this.value = value;
    }

    @Override
    public void set(TypeVarId id, ItemCollection item, Variable variable, Integer value) {
        this.setId(id);
        this.setItem(item);
        this.setVariable(variable);
        this.value = value;
    }

}