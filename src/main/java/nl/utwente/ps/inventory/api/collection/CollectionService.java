package nl.utwente.ps.inventory.api.collection;

import java.util.*;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final CollectionMapper mapper;
    private final ItemMapper itemMapper;

    public CollectionService(CollectionRepository collectionRepository, CollectionMapper mapper, ItemMapper itemMapper) {
        this.collectionRepository = collectionRepository;
        this.mapper = mapper;
        this.itemMapper = itemMapper;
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
        if (collection.getId() != null && collectionRepository.existsById(collection.getId())) {
            throw new IllegalStateException("Collection with ID " + collection.getId() + " already exists.");
        }
        System.out.println(newCollection);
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
        Set<Item> itemsEntity = itemMapper.itemToEntitySet(items);
        items.add(item);
        dto.setItems(items);
        collection.setItems(itemsEntity);
        return dto;
    }

    @Transactional
    public void deleteAll(){
        collectionRepository.deleteAll();
    }

}
