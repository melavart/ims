package nl.utwente.ps.inventory.api.collection;

import java.util.*;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.TypeVar;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final CollectionMapper mapper;
    private final ItemMapper itemMapper;
    private final TypeVarMapper typeVarMapper;

    public CollectionService(CollectionRepository collectionRepository, CollectionMapper mapper, ItemMapper itemMapper, TypeVarMapper typeVarMapper) {
        this.collectionRepository = collectionRepository;
        this.mapper = mapper;
        this.itemMapper = itemMapper;
        this.typeVarMapper = typeVarMapper;
    }
    @Transactional
    public List<CollectionDTO> getAll() {
        return mapper.collectionToDTOList(collectionRepository.findAll());
    }
    @Transactional
    public CollectionDTO getCollectionById(Integer collectionId){
         Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
         return mapper.collectionToCollectionDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
        }
    @Transactional
    public void deleteCollection(Integer collectionId){
        collectionRepository.deleteById(collectionId);
    }

    @Transactional
    public CollectionDTO createCollection(CollectionDTO collection){
        ItemCollection newCollection = mapper.collectionToCollectionEntity(collection);
        if (collection.getId() != null && collectionRepository.existsByName(collection.getName())) {
            throw new IllegalStateException("Collection with ID " + collection.getId() + " already exists.");
        }
        return mapper.collectionToCollectionDTO(collectionRepository.save(newCollection));
    }
    @Transactional
    public Set<ItemDTO> getItemsCollection(Integer collectionId){
        Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
        CollectionDTO dto = mapper.collectionToCollectionDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
        return dto.getItems();
    }

    @Transactional
    public CollectionDTO addItemToCollection(Integer collectionId, ItemDTO item) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));
        CollectionDTO dto = mapper.collectionToCollectionDTO(collection);
        Set<ItemDTO> items = dto.getItems();
        items.add(item);
        dto.setItems(items);
        Set<Item> itemsEntity = itemMapper.itemToEntitySet(items);
        collection.setItems(itemsEntity);
        collectionRepository.save(collection);
        return dto;
    }

    @Transactional
    public void deleteAll(){
        collectionRepository.deleteAll();
    }

    @Transactional
    public CollectionDTO addVariableToCollection(Integer collectionId, TypeVarDTO<?> variable) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));
        CollectionDTO dto = mapper.collectionToCollectionDTO(collection);
        Set<TypeVarDTO<?>> variables = dto.getVariables();
        variables.add(variable);
        dto.setVariables(variables);
        Set<TypeVar<?>> variableEntity = typeVarMapper.generalTypeVarSetToEntity(variables);
        collection.setVariables(variableEntity);
        collectionRepository.save(collection);
        return dto;
    }

}
