package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.database.Item;
import org.mapstruct.Mapper;

import java.util.Set;

@Mapper(componentModel = "spring", uses = {TypeVarMapper.class})

public interface ItemMapper {
    ItemDTO itemToItemDTO(Item item);

    Item itemToItemEntity(ItemDTO itemDTO);

    Set<ItemDTO> itemToDTOSet(Set<Item> items);

    Set<Item> itemToEntitySet(Set<ItemDTO> itemDTOs);
}
