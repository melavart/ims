package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.lang.Integer;


@Setter
@Getter
@Entity
@EqualsAndHashCode
@Table(name = "BorrowItem")
@AllArgsConstructor
@NoArgsConstructor
public class BorrowItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_collection_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ItemCollection itemCollection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private BorrowRequest request;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "borrow_date", nullable = false)
    private Long borrowDate;

    @Column(name = "borrowed_until", nullable = false)
    private Long borrowedUntil;

    @Column(name = "return_date")
    private Long returnDate;


}