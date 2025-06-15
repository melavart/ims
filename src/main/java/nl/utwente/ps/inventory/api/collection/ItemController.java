package nl.utwente.ps.inventory.api.collection;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/item")
public class ItemController {
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Gets the list of all items.
     *
     * @return list of all items
     */
    @GetMapping("/")
    List<ItemDTO> items() {
        return itemService.getAllItems();
    }

    /**
     * Gets an item by its identifier
     *
     * @param itemId the identifier of the collection
     * @return the collection associated with the identifier
     */
    @GetMapping("/{itemId}")
    public ItemDTO getItem(@Valid @PathVariable Integer itemId) {
        return itemService.getItemById(itemId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param itemId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void deleteCollection(@PathVariable Integer itemId) {
        itemService.deleteItem(itemId);
    }

    @Transactional
    @PutMapping("/{itemId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void updateItem(@PathVariable Integer itemId, @RequestBody ItemDTO item) {
        itemService.updateItemByUser(itemId, item);
    }
}
