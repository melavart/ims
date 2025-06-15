package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.order.OrderDTO;
import nl.utwente.ps.inventory.database.ItemOrder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")

public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "itemCollection.id", target = "collectionId")
    @Mapping(source = "project.id", target = "projectId")
    OrderDTO toDTO(ItemOrder order);

    @Mapping(source = "userId", target = "user.id")
    @Mapping(source = "collectionId", target = "itemCollection.id")
    @Mapping(source = "projectId", target = "project.id")
    ItemOrder toEntity(OrderDTO order);

}
