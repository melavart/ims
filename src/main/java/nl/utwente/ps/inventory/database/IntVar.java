package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
public class IntVar {
    @EmbeddedId
    private IntVarId id;

    @MapsId("itemId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemCollection item;

    @MapsId("variableId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variable_id", nullable = false)
    private Variable variable;

    @Column(name = "value", nullable = false)
    private Integer value;

    public IntVar() {
    }

    public IntVar(IntVarId id, ItemCollection item, Variable variable, Integer value) {
        this.id = id;
        this.item = item;
        this.variable = variable;
        this.value = value;
    }

    public IntVarId getId() {
        return id;
    }

    public void setId(IntVarId id) {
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

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

}