package nl.utwente.ps.inventory.api.borrow;

import jakarta.annotation.Nonnull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowRequestWithItemsDTO {

    @Nonnull
    private BorrowRequestDTO borrowRequest;
    @Nonnull
    private List<BorrowItemDTO> borrowedItems;
}