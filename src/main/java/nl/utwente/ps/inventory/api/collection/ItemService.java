package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.exception.ItemNotFoundException;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final CollectionMapper collectionMapper;

    public ItemService(ItemRepository itemRepository, ItemMapper itemMapper, CollectionMapper collectionMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
        this.collectionMapper = collectionMapper;
    }

    @Transactional
    public List<ItemDTO> getAllItems() {
        return itemMapper.listToItemDTO(itemRepository.findAll());
    }

    @Transactional
    public ItemDTO getItemById(Integer itemId){
        Optional<Item> item = itemRepository.findById(itemId);
        return itemMapper.itemToItemDTO(item.orElseThrow(() -> new ItemNotFoundException(itemId)));
    }

    @Transactional
    public ItemDTO createItem(ItemDTO item) {
        Item newItem = itemMapper.itemToItemEntity(item);
        return itemMapper.itemToItemDTO(itemRepository.save(newItem));
    }

    @Transactional
    public ItemDTO updateItem(Integer id, ItemDTO updatedItem) {
        return itemMapper.itemToItemDTO(itemRepository.findById(id)
                .map(existingItem -> {
                    existingItem.setItemCollection(collectionMapper.collectionToCollectionEntity(updatedItem.getItemCollection()));
                    existingItem.setCondition(updatedItem.getCondition());
                    existingItem.setStatus(updatedItem.getStatus());
                    return itemRepository.save(existingItem);
                })
                .orElseThrow(() -> new IllegalArgumentException("Item with ID " + id + " not found")));
    }

    @Transactional
    public void deleteItem(Integer id) {
        itemRepository.deleteById(id);
    }
}