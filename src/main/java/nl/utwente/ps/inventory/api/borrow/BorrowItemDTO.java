package nl.utwente.ps.inventory.api.borrow;

import jakarta.annotation.Nonnull;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowItemDTO {

    private Integer id;
    @Nonnull
    private Integer userId;
    @Nonnull
    private Integer itemCollectionId;
    private Integer itemId;
    private String itemName;
    private Integer requestId;
    @Nonnull
    private Integer quantity;
    private Long borrowDate;
    private Long borrowedUntil;
    private Long returnDate;

    /**
     * Generate an identifier which contains all data that should match all borrow details that cannot be changed
     * @return a string containing the identifier
     */
    public String getIdentifier() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append(";");
        sb.append(userId).append(";");
        sb.append(itemCollectionId).append(";");
        sb.append(itemId).append(";");
        sb.append(requestId).append(";");
        sb.append(quantity).append(";");
        sb.append(borrowDate).append(";");
        return sb.toString();
    }
}