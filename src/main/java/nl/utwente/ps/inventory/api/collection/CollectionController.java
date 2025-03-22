package nl.utwente.ps.inventory.api.collection;


import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionsService;

    public CollectionController(CollectionService collectionsService) {
        this.collectionsService = collectionsService;
    }


    @GetMapping("/")
    List<CollectionDTO> collections() {
        return collectionsService.getAll();
    }

    @PostMapping("/")
    public CollectionDTO createCollection(@RequestBody CollectionDTO collection) {
        return collectionsService.createCollection(collection);
    }

    @GetMapping("/{collectionId}")
    public CollectionDTO getCollection(@PathVariable Integer collectionId) {
        return collectionsService.getCollectionById(collectionId);
    }

    @DeleteMapping("/{collectionId}")
    public void deleteCollection(@PathVariable Integer collectionId) {
        collectionsService.deleteCollection(collectionId);
    }

    @GetMapping("/{collectionId}/item")
    public List<ItemDTO> getItemsCollection(@PathVariable Integer collectionId) {
        return collectionsService.getItemsInCollection(collectionId);
    }

    @PostMapping("/{collectionId}/item")
    public ItemDTO addItemToCollection(@RequestBody ItemDTO item, @PathVariable Integer collectionId) {
        return collectionsService.addItemToCollection(collectionId, item);
    }


}
