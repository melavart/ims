package nl.utwente.ps.inventory.api.borrow;

import lombok.*;
import nl.utwente.ps.inventory.database.ResponseStatus;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowRequestWithItemsDTO {

    private BorrowRequestDTO borrowRequestDTO;
    private List<BorrowItemDTO> borrowedItems;
}