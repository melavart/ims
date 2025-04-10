package nl.utwente.ps.inventory.api.borrow;

import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowItemDTO {

    private Integer id;
    @NonNull
    private Integer userId;
    @NonNull
    private Integer itemCollectionId;
    private Integer itemId;
    private String itemName;
    private Integer requestId;
    @NonNull
    private Integer quantity;
    private Long borrowDate;
    @NonNull
    private Long borrowedUntil;
    private Long returnDate;

}