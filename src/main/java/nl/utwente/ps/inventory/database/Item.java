package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_collection_id", nullable = false)
    @JsonBackReference
    private ItemCollection itemCollection;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "state", nullable = false)
    private ItemCondition condition;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    public Item() {
    }

    public Item(Integer id, ItemCollection itemCollection, ItemCondition condition, ItemStatus status) {
        this.id = id;
        this.itemCollection = itemCollection;
        this.condition = condition;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public ItemCollection getItemCollection() {
        return itemCollection;
    }

    public void setItemCollection(ItemCollection itemCollection) {
        this.itemCollection = itemCollection;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public void setCondition(ItemCondition state) {
        this.condition = state;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

}