package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", uses = TypeVarMapper.class)
public interface CollectionMapper {

    @Mapping(target = "items", source = "items")
    CollectionDTO toDTO(ItemCollection collection);

    @Mapping(target = "items", source = "items")
    ItemCollection toEntity(CollectionDTO userDTO);

    List<CollectionDTO> toDTOList(List<ItemCollection> collection);

    List<ItemCollection> toEntityList(List<CollectionDTO> DTOs);

    Set<ItemDTO> itemListToDTO(Set<Item> items);

    Set<Item> itemListToEntity(Set<ItemDTO> itemDTOs);
}
