package nl.utwente.ps.inventory.database;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Setter
@Getter
@EqualsAndHashCode
@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_collection_id", nullable = false)
    @JsonBackReference
    @OnDelete(action = OnDeleteAction.CASCADE)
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

}