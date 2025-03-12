package nl.utwente.ps.inventory.api.borrow;

import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.BorrowRequest;

import java.time.LocalDate;

public class BorrowItemDTO {

    private Integer id;
    private Integer userId;
    private Integer itemCollectionId;
    private Integer itemId;
    private Integer requestId;
    private Integer quantity;
    private LocalDate borrowDate;
    private Integer borrowDuration;
    private LocalDate returnDate;

    public BorrowItemDTO() {}

    public BorrowItemDTO(BorrowItem borrowItem) {
        this.id = borrowItem.getId();
        this.userId = borrowItem.getUser().getId();
        this.itemCollectionId = borrowItem.getItemCollection().getId();
        this.itemId = borrowItem.getItem().getId();
        this.requestId = borrowItem.getRequest().getId();
        this.quantity = borrowItem.getQuantity();
        this.borrowDate = borrowItem.getBorrowDate();
        this.borrowDuration = borrowItem.getBorrowDuration();
        this.returnDate = borrowItem.getReturnDate();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getItemCollectionId() {
        return itemCollectionId;
    }

    public void setItemCollectionId(Integer itemCollectionId) {
        this.itemCollectionId = itemCollectionId;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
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

    public BorrowItem createBorrowItem(User user, ItemCollection itemCollection, Item item, BorrowRequest request) {
        return new BorrowItem(id, user, itemCollection, item, request, quantity, borrowDate, borrowDuration, returnDate);
    }
}