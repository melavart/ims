package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.BorrowRequest;
import nl.utwente.ps.inventory.database.Item;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
public interface BorrowItemMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "itemCollectionId", source = "itemCollection.id")
    @Mapping(target = "itemId", source = "item")
    @Mapping(target = "itemName", source = "itemCollection.name")
    @Mapping(target = "requestId", source = "request")
    BorrowItemDTO toDTO(BorrowItem borrowItem);

    @Mapping(target = "user.id", source="userId")
    @Mapping(target = "itemCollection.id", source = "itemCollectionId")
    @Mapping(target = "itemCollection.name", source = "itemName")
    @Mapping(target = "item", source = "itemId")
    @Mapping(target = "request", source = "requestId")
    BorrowItem toEntity(BorrowItemDTO borrowItemDTO);

    List<BorrowItemDTO> toDTOList(List<BorrowItem> borrowItems);

    List<BorrowItem> toEntityList(List<BorrowItemDTO> borrowItemDTOs);

    default Item itemIdToItem(Integer itemId) {
        if (itemId == null) return null;
        Item item = new Item();
        item.setId(itemId);
        return item;
    }

    default Integer itemToItemId(Item item) {
        if (item == null) return null;
        return item.getId();
    }

    default BorrowRequest requestIdToRequest(Integer requestId) {
        if (requestId == null) return null;
        BorrowRequest request = new BorrowRequest();
        request.setId(requestId);
        return request;
    }

    default Integer requestToRequestId(BorrowRequest request) {
        if (request == null) return null;
        return request.getId();
    }
}