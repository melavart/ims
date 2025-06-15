package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.database.Item;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", uses = {TypeVarMapper.class, CollectionMapper.class})

public interface ItemMapper {
    ItemDTO itemToItemDTO(Item item);

    @Mapping(target = "project", ignore = true)
    Item itemToItemEntity(ItemDTO itemDTO);

    List<ItemDTO> listToItemDTO(List<Item> items);
}
