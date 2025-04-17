package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@EqualsAndHashCode
@Entity
@Table(name = "ItemDamage")
@AllArgsConstructor
@NoArgsConstructor
@ToString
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
    private Long reportedDate;

    @Column(name = "quantity")
    private Integer quantity;


}