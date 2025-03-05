package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
public class StringVar {
    @EmbeddedId
    private StringVarId id;

    @MapsId("itemId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private ItemCollection item;

    @MapsId("variableId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variable_id", nullable = false)
    private Variable variable;

    @Lob
    @Column(name = "value", nullable = false)
    private String value;

    public StringVar() {
    }

    public StringVar(StringVarId id, ItemCollection item, Variable variable, String value) {
        this.id = id;
        this.item = item;
        this.variable = variable;
        this.value = value;
    }

    public StringVarId getId() {
        return id;
    }

    public void setId(StringVarId id) {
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

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

}