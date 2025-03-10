package nl.utwente.ps.inventory.database;

import jakarta.persistence.*;
import jdk.jfr.DataAmount;

import java.time.LocalDate;


@Entity
@Table(name = "BorrowItem")
public class   BorrowItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_collection_id", nullable = false)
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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ItemCollection getItemCollection() {
        return itemCollection;
    }

    public void setItemCollection(ItemCollection itemCollection) {
        this.itemCollection = itemCollection;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public BorrowRequest getRequest() {
        return request;
    }

    public void setRequest(BorrowRequest request) {
        this.request = request;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Integer getBorrowDuration() {
        return borrowDuration;
    }

    public void setBorrowDuration(Integer borrowDuration) {
        this.borrowDuration = borrowDuration;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

}