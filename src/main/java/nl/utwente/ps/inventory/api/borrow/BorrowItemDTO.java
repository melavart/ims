package nl.utwente.ps.inventory.api.borrow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.database.*;

import java.time.LocalDate;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowItemDTO {

    private Integer id;

//    private UserDTO user;
//
//    private CollectionDTO itemCollection;
//
//    private ItemDTO item;
//
//    private BorrowRequestDTO request;

    private Integer userId;
    private Integer itemCollectionId;
    private Integer itemId;
    private String itemName;
    private Integer requestId;
    private Integer quantity;
    private Integer borrowDate;
    private Integer borrowDuration;
    private Integer returnDate;

//    public BorrowItemDTO(BorrowItem borrowItem) {
//        System.out.println("Mapping BorrowItem to BorrowItemDTO...");
//        System.out.println("BorrowItem ID: " + borrowItem.getId());
//        System.out.println("User: " + (borrowItem.getUser() != null ? borrowItem.getUser().getId() : "null"));
//        System.out.println("ItemCollection: " + (borrowItem.getItemCollection() != null ? borrowItem.getItemCollection().getId() : "null"));
//        System.out.println("Item: " + (borrowItem.getItem() != null ? borrowItem.getItem().getId() : "null"));
//        System.out.println("Request: " + (borrowItem.getRequest() != null ? borrowItem.getRequest().getId() : "null"));
//
//        this.id = borrowItem.getId();
//        this.userId = borrowItem.getUser() != null ? borrowItem.getUser().getId() : null;
//        this.itemCollectionId = borrowItem.getItemCollection() != null ? borrowItem.getItemCollection().getId() : null;
//        this.itemId = borrowItem.getItem() != null ? borrowItem.getItem().getId() : null;
//        this.requestId = borrowItem.getRequest() != null ? borrowItem.getRequest().getId() : null;
//        this.quantity = borrowItem.getQuantity();
//        this.borrowDate = borrowItem.getBorrowDate();
//        this.borrowDuration = borrowItem.getBorrowDuration();
//        this.returnDate = borrowItem.getReturnDate();
//    }
//    public BorrowItemDTO() {}
//
//    public BorrowItemDTO(BorrowItem borrowItem) {
//        this.id = borrowItem.getId();
//        this.userId = borrowItem.getUser().getId();
//        this.itemCollectionId = borrowItem.getItemCollection().getId();
//        this.itemId = borrowItem.getItem().getId();
//        this.requestId = borrowItem.getRequest().getId();
//        this.quantity = borrowItem.getQuantity();
//        this.borrowDate = borrowItem.getBorrowDate();
//        this.borrowDuration = borrowItem.getBorrowDuration();
//        this.returnDate = borrowItem.getReturnDate();
//    }

//    public BorrowItem createBorrowItem(User user, ItemCollection itemCollection, Item item, BorrowRequest request) {
//        return new BorrowItem(id, user, itemCollection, item, request, quantity, borrowDate, borrowDuration, returnDate);
//    }
}