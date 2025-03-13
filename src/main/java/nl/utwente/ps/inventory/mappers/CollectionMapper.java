package nl.utwente.ps.inventory.mappers;

import java.util.List;
import java.util.Set;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.TypeVar;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = TypeVarMapper.class)
public interface CollectionMapper {

    Set<TypeVar<?>> toEntitySet(Set<TypeVarDTO<?>> typeVarDTOs);
    Set<TypeVarDTO<?>> toDTOSet(Set<TypeVar<?>> value);



    @Mapping(target = "items", source = "items")
    CollectionDTO toDTO(ItemCollection collection);

    @Mapping(target = "items", source = "items")
    ItemCollection toEntity(CollectionDTO userDTO);

    List<CollectionDTO> toDTOList(List<ItemCollection> collection);

    List<ItemCollection> toEntityList(List<CollectionDTO> DTOs);

    Set<ItemDTO> itemListToDTO(Set<Item> items);

    Set<Item> itemListToEntity(Set<ItemDTO> itemDTOs);
}
