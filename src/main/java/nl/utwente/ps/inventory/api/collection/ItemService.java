package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.database.Item;
import nl.utwente.ps.inventory.repository.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    public Optional<Item> findById(Integer id) {
        return itemRepository.findById(id);
    }

    public Item createItem(Item item) {
        return itemRepository.save(item);
    }

    public Item updateItem(Integer id, Item updatedItem) {
        return itemRepository.findById(id)
                .map(existingItem -> {
                    existingItem.setItemCollection(updatedItem.getItemCollection());
                    existingItem.setCondition(updatedItem.getCondition());
                    existingItem.setStatus(updatedItem.getStatus());
                    return itemRepository.save(existingItem);
                })
                .orElseThrow(() -> new IllegalArgumentException("Item with ID " + id + " not found"));
    }

    public void deleteItem(Integer id) {
        itemRepository.deleteById(id);
    }
}