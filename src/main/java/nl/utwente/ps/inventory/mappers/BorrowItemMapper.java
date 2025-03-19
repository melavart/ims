package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface BorrowItemMapper {

    BorrowItemDTO borrowItemToBorrowItemDTO(BorrowItem borrowItem);

    BorrowItem borrowItemDTOToBorrowItem(BorrowItemDTO borrowItemDTO);

    List<BorrowItemDTO> borrowItemToDTOSet(List<BorrowItem> borrowItems);

    List<BorrowItem> borrowItemToEntitySet(List<BorrowItemDTO> borrowItemDTOs);
}