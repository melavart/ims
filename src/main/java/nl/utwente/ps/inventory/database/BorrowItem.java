package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;


@Setter
@Getter
@Entity
@EqualsAndHashCode
@Table(name = "BorrowItem")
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

    @Column(name = "borrow_date")
    private LocalDate borrowDate;

    @Column(name = "borrow_duration")
    private Integer borrowDuration;

    @Column(name = "return_date")
    private LocalDate returnDate;

    public BorrowItem() {
    }

    public BorrowItem(Integer id, User user, ItemCollection itemCollection, Item item, BorrowRequest request, Integer quantity, LocalDate borrowDate, Integer borrowDuration, LocalDate returnDate) {
        this.id = id;
        this.user = user;
        this.itemCollection = itemCollection;
        this.item = item;
        this.request = request;
        this.quantity = quantity;
        this.borrowDate = borrowDate;
        this.borrowDuration = borrowDuration;
        this.returnDate = returnDate;
    }

}