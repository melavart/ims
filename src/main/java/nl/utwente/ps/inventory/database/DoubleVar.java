package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
public class DoubleVar {
    @EmbeddedId
    private DoubleVarId id;

    @MapsId("itemId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemCollection item;

    @MapsId("variableId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variable_id", nullable = false)
    private Variable variable;

    @Column(name = "value", nullable = false)
    private Double value;

    public DoubleVar() {
    }

    public DoubleVar(DoubleVarId id, ItemCollection item, Variable variable, Double value) {
        this.id = id;
        this.item = item;
        this.variable = variable;
        this.value = value;
    }

    public DoubleVarId getId() {
        return id;
    }

    public void setId(DoubleVarId id) {
        this.id = id;
    }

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

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

}