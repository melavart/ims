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

    List<ItemCollection> collectionToEntityList(List<BaseCollectionDTO> DTOs);

    CollectionDTO collectionToCollectionVarDTO(BaseCollectionDTO collection);

    BaseCollectionDTO createDTOtoBaseDTO(CreateCollectionDTO collection);

    CollectionDTO createDTOtoCollectionDTO(CreateCollectionDTO collection);

    CreateCollectionDTO collectionDTOToCreateCollectionDTO(CollectionDTO collection);

    CreateCollectionDTO baseCollectionDTOToCreateCollectionDTO(BaseCollectionDTO collection);
}
