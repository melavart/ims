package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionVarDTO;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TypeVarMapper.class, ItemMapper.class, CategoryMapper.class})

public interface CollectionMapper {

    @Mapping(source = "category", target = "category", qualifiedByName = "toBaseCategoryDTO")
    CollectionDTO collectionToCollectionDTO(ItemCollection collection);

    ItemCollection collectionToCollectionEntity(CollectionDTO collectionDTO);

    List<CollectionDTO> collectionToDTOList(List<ItemCollection> collection);

    List<ItemCollection> collectionToEntityList(List<CollectionDTO> DTOs);

    CollectionVarDTO collectionToCollectionVarDTO(CollectionDTO collection);
    CollectionDTO varToCollectionDTO(CollectionVarDTO collection);
}
