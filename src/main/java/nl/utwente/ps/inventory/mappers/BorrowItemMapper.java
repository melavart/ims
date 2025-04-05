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

    @Mappings({
            @Mapping(target = "userId", source = "user.id"),
            @Mapping(target = "itemCollectionId", source = "itemCollection.id"),
            @Mapping(target = "itemId", source = "item.id"),
            @Mapping(target = "itemName", source = "itemCollection.name"),
            @Mapping(target = "requestId", source = "request.id")
    })
    BorrowItemDTO borrowItemToBorrowItemDTO(BorrowItem borrowItem);

    @Mappings({
            @Mapping(target = "user", ignore = true), // Will be set in the service layer
            @Mapping(target = "itemCollection", ignore = true),
            @Mapping(target = "item", ignore = true),
            @Mapping(target = "request", ignore = true)
    })
    BorrowItem borrowItemDTOToBorrowItem(BorrowItemDTO borrowItemDTO);

    List<BorrowItemDTO> borrowItemToDTOList(List<BorrowItem> borrowItems);

    List<BorrowItem> borrowItemToEntityList(List<BorrowItemDTO> borrowItemDTOs);
}