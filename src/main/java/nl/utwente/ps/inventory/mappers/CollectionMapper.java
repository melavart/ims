package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = { TypeVarMapper.class, ItemMapper.class, CategoryMapper.class })

public interface CollectionMapper {


    CollectionDTO collectionToCollectionDTO(ItemCollection collection);

    ItemCollection collectionToCollectionEntity(CollectionDTO collectionDTO);

    List<CollectionDTO> collectionToDTOList(List<ItemCollection> collection);

    List<ItemCollection> collectionToEntityList(List<CollectionDTO> DTOs);
}
