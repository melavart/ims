package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@MappedSuperclass
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class TypeVar<T> {

    @EmbeddedId
    private TypeVarId id;

    @MapsId("itemId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    @JsonBackReference
    private ItemCollection item;

    @MapsId("variableId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variable_id", nullable = false)
    @JsonBackReference
    private Variable variable;

    protected TypeVar() {
    }

    public abstract T getValue();

    public abstract void setValue(T value);

    public ItemCollection getItem() {
        return item;
    }

    public void setItem(ItemCollection item) {
        this.item = item;
    }

    public Variable getVariable() {
        return variable;
    }

    public void setVariable(Variable variable) {
        this.variable = variable;
    }

    public TypeVarId getId() {
        return id;
    }

    public void setId(TypeVarId id) {
        this.id = id;
    }

    /**
     * Set all values.
     * <p>
     * Can be used for creating instances using <code>VariableType</code>
     * </p>
     */
    public abstract void set(TypeVarId id, ItemCollection item, Variable variable, T value);
}
