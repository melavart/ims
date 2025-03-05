package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;

@Entity
public class Item {
    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_collection_id", nullable = false)
    private ItemCollection itemCollection;

    @Column(name = "state", nullable = false)
    private Integer state;

    @Column(name = "status", nullable = false)
    private Integer status;

    public Item() {
    }

    public Item(Integer id, ItemCollection itemCollection, Integer state, Integer status) {
        this.id = id;
        this.itemCollection = itemCollection;
        this.state = state;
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

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

}