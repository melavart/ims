package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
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
    BorrowItemDTO toDTO(BorrowItem borrowItem);

    @Mapping(target = "user.id", source="userId")
    @Mapping(target = "itemCollection.id", source = "itemCollectionId")
    @Mapping(target = "item.id", source = "itemId")
    @Mapping(target = "request.id", source = "requestId")
    BorrowItem toEntity(BorrowItemDTO borrowItemDTO);

    List<BorrowItemDTO> toDTOList(List<BorrowItem> borrowItems);

    List<BorrowItem> toEntityList(List<BorrowItemDTO> borrowItemDTOs);
}