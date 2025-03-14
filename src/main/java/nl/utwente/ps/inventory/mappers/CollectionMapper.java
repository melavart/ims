package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", uses = { TypeVarMapper.class, ItemMapper.class }, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CollectionMapper {

    @Mapping(target = "items", source = "items")
    CollectionDTO collectionToCollectionDTO(ItemCollection collection);

    @Mapping(target = "items", source = "items")
    ItemCollection collectionToCollectionEntity(CollectionDTO collectionDTO);

    List<CollectionDTO> collectionToDTOList(List<ItemCollection> collection);

    List<ItemCollection> collectionToEntityList(List<CollectionDTO> DTOs);
}
