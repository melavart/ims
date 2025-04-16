package nl.utwente.ps.inventory.api.borrow;

import jakarta.annotation.Nonnull;
import lombok.*;
import nl.utwente.ps.inventory.utils.ical.ICalGenerator;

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
}