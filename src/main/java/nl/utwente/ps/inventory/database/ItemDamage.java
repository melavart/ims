package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@EqualsAndHashCode
@Entity
public class ItemDamage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "borrow_id", nullable = false)
    private BorrowItem borrow;

    @Lob
    @Column(name = "description", nullable = false)
    private String description;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "state", nullable = false)
    private DamageCondition damageCondition;

    @Column(name = "reported_date", nullable = false)
    private Integer reportedDate;

    @Column(name = "quantity")
    private Integer quantity;

    public ItemDamage() {
    }

    public ItemDamage(Integer id, BorrowItem borrow, String description, DamageCondition damageCondition, Integer reportedDate, Integer quantity) {
        this.id = id;
        this.borrow = borrow;
        this.description = description;
        this.damageCondition = damageCondition;
        this.reportedDate = reportedDate;
        this.quantity = quantity;
    }

}