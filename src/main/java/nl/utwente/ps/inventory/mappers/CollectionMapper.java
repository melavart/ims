package nl.utwente.ps.inventory.mappers;

import java.util.List;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.collection.TypeVarDTO;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.TypeVarId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CollectionMapper {
    @Mapping(target = "items", source = "items")
    @Mapping(target = "variables", source = "variables")
    CollectionDTO toDTO(ItemCollection collection);

    @Mapping(target = "items", source = "items")
    @Mapping(target = "variables", source = "variables")
    ItemCollection toEntity(CollectionDTO userDTO);

    List<CollectionDTO> toDTOList(List<ItemCollection> collection);

    List<ItemCollection> toEntityList(List<CollectionDTO> DTOs);

    List<ItemDTO> itemListToDTO(List<Item> items);

    List<Item> itemListToEntity(List<ItemDTO> itemDTOs);

    List<TypeVarDTO> variableListToDTO(List<TypeVarId> vars);

    List<TypeVarId> variableListToEntity(List<TypeVarDTO> dtos);
}
