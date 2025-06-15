package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CreateCollectionDTO;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;


@Mapper(componentModel = "spring", uses = {TypeVarMapper.class, ItemMapper.class, CategoryMapper.class, ProjectMapper.class})

public interface CollectionMapper {

    @Mapping(source = "category", target = "category", qualifiedByName = "toBaseCategoryDTO")
    CollectionDTO collectionToCollectionDTO(ItemCollection collection);

    ItemCollection collectionToCollectionEntity(CollectionDTO CollectionDTO);

    List<CollectionDTO> collectionToDTOList(List<ItemCollection> collection);

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "project", ignore = true)
    CollectionDTO collectionToCollectionVarDTO(BaseCollectionDTO collection);

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "project", ignore = true)
    CollectionDTO createDTOtoCollectionDTO(CreateCollectionDTO collection);

    @Mapping(target = "categoryId", ignore = true)
    @Mapping(target = "projectId", ignore = true)
    @Mapping(target = "variables", ignore = true)
    CreateCollectionDTO collectionDTOToCreateCollectionDTO(CollectionDTO collection);
}
