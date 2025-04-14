package nl.utwente.ps.inventory.api.borrow;

import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BorrowRequestWithItemsDTO {

    private BorrowRequestDTO borrowRequest;
    private List<BorrowItemDTO> borrowedItems;
}