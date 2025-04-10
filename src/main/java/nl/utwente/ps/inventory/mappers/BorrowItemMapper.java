package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Mapper(componentModel = "spring")
public interface BorrowItemMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "itemCollectionId", source = "itemCollection.id")
    @Mapping(target = "itemId", source = "item.id")
    @Mapping(target = "itemName", source = "itemCollection.name")
    @Mapping(target = "requestId", source = "request.id")
    BorrowItemDTO borrowItemToBorrowItemDTO(BorrowItem borrowItem);

    @Mapping(target = "user.id", source="userId")
    @Mapping(target = "itemCollection.id", source = "itemCollectionId")
    @Mapping(target = "item.id", source = "itemId")
    @Mapping(target = "request.id", source = "requestId")
    BorrowItem borrowItemDTOToBorrowItem(BorrowItemDTO borrowItemDTO);

    List<BorrowItemDTO> borrowItemToDTOList(List<BorrowItem> borrowItems);

    List<BorrowItem> borrowItemToEntityList(List<BorrowItemDTO> borrowItemDTOs);
}