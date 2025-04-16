package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.exception.ItemNotFoundException;
import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * The service that deals with operations on each hardware item. It handles creating, deleting and updating
 * an item in the database.
 */
@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final CollectionMapper collectionMapper;

    /**
     * Constructor for the item service
     *
     * @param itemRepository   repository of the item, connection to the database
     * @param itemMapper       mapper for the item, maps item data transfer object to entity
     * @param collectionMapper mapper for the collection, maps collection data transfer object to entity
     */
    public ItemService(ItemRepository itemRepository, ItemMapper itemMapper, CollectionMapper collectionMapper) {
        this.itemRepository = itemRepository;
        this.itemMapper = itemMapper;
        this.collectionMapper = collectionMapper;
    }

    /**
     * Gets all hardware items into the repository.
     *
     * @return a list of the hardware items in the database
     */
    @Transactional
    public List<ItemDTO> getAllItems() {
        return itemMapper.listToItemDTO(itemRepository.findAll());
    }

    /**
     * Gets a hardware item by its identifier in the database.
     *
     * @param itemId the identifier of hardware item
     * @return an item data transfer object
     */
    @Transactional
    public ItemDTO getItemById(Integer itemId) {
        Optional<Item> item = itemRepository.findById(itemId);
        return itemMapper.itemToItemDTO(item.orElseThrow(() -> new ItemNotFoundException(itemId)));
    }

    /**
     * Creates a new hardware item into the database.
     *
     * @param item the hardware item to be created
     * @return the item created
     */
    @Transactional
    public ItemDTO createItem(ItemDTO item) {
        Item newItem = itemMapper.itemToItemEntity(item);
        return itemMapper.itemToItemDTO(itemRepository.save(newItem));
    }

    /**
     * Gets a list of items by the collection they are linked to
     *
     * @param collection collection of the items
     * @return list of items in a collection
     */
    public List<ItemDTO> getItemsByCollection(CollectionDTO collection) {
        return itemMapper.listToItemDTO(itemRepository.getAllByItemCollection(collectionMapper.collectionToCollectionEntity(collection)));
    }

    /**
     * Get all items of a collection mapped by their condition.
     *
     * @param collection the collection to get the items from
     * @return a map with the item condition as key and a list of all items with that condition as value
     */
    public Map<ItemCondition, List<ItemDTO>> getItemsByCollectionAndCondition(CollectionDTO collection) {
        // Fetch available items in the collection
        Map<ItemCondition, List<ItemDTO>> availableItems = new EnumMap<>(ItemCondition.class);
        for (ItemDTO item : getItemsByCollection(collection)) {
            availableItems.computeIfAbsent(item.getCondition(), _ -> new ArrayList<>()).add(item);
        }

        return availableItems;
    }

    /**
     * Updates and saves an existing hardware item.
     *
     * @param id          the identifier of the item
     * @param updatedItem the updated item that should be saved
     */
    @Transactional
    public void updateItem(Integer id, ItemDTO updatedItem) {
        itemMapper.itemToItemDTO(itemRepository.findById(id)
                .map(existingItem -> {
                    existingItem.setItemCollection(collectionMapper.collectionToCollectionEntity(updatedItem.getItemCollection()));
                    existingItem.setCondition(updatedItem.getCondition());
                    existingItem.setStatus(updatedItem.getStatus());
                    return itemRepository.save(existingItem);
                })
                .orElseThrow(() -> new IllegalArgumentException("Item with ID " + id + " not found")));
    }

    @Transactional
    public void updateItemByUser(Integer id, ItemDTO updatedItem) {
        itemMapper.itemToItemDTO(itemRepository.findById(id)
                .map(existingItem -> {
                    existingItem.setCondition(updatedItem.getCondition());
                    return itemRepository.save(existingItem);
                })
                .orElseThrow(() -> new IllegalArgumentException("Item with ID " + id + " not found")));
    }

    /**
     * Deletes an item saved in the database under identifier
     *
     * @param id identifier of the item
     */
    @Transactional
    public void deleteItem(Integer id) {
        itemRepository.deleteById(id);
    }


    /**
     * Deletes all items in the database.
     */
    @Transactional
    public void deleteAll() {
        itemRepository.deleteAll();
    }

}