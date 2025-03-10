package nl.utwente.ps.inventory.api.collection;

import java.util.*;
import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final CollectionMapper mapper;

    public CollectionService(CollectionRepository collectionRepository, CollectionMapper mapper){
        this.collectionRepository = collectionRepository;
        this.mapper = mapper;
    }
    public List<CollectionDTO> getAll() {
        return mapper.toDTOList(collectionRepository.findAll());
    }

    public CollectionDTO getCollectionById(Integer collectionId){
         Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
         return mapper.toDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
        }
    public void deleteCollection(Integer collectionId){
        collectionRepository.deleteById(collectionId);
    }


    public CollectionDTO createCollection(CollectionDTO collection){
        ItemCollection newCollection = mapper.toEntity(collection);
        //TODO check if the collection exists already
        return mapper.toDTO(collectionRepository.save(newCollection));
    }
    public Set<ItemDTO> getItemsCollection(Integer collectionId){
        Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
        CollectionDTO dto = mapper.toDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
        return dto.getItems();
    }

    public CollectionDTO addItemToCollection(Integer collectionId, ItemDTO item) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));
        CollectionDTO dto = mapper.toDTO(collection);
        Set<ItemDTO> items = dto.getItems();
        Set<Item> itemsEntity = mapper.itemListToEntity(items);
        items.add(item);
        dto.setItems(items);
        collection.setItems(itemsEntity);
        return dto;
    }

}
