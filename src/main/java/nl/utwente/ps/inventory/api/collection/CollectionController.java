package nl.utwente.ps.inventory.api.collection;


import java.util.List;
import java.util.Set;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionsService;

    public CollectionController(CollectionService collectionsService) { this.collectionsService = collectionsService; }


    @GetMapping("/")
    List<CollectionDTO> collections() {
        return collectionsService.getAll();
    }

    @PostMapping("/")
    public CollectionDTO createCollection(@RequestBody CollectionDTO collection) {
        return collectionsService.createCollection(collection);
    }

    @GetMapping("/{collectionId}")
    public CollectionDTO getCollection(@PathVariable Integer collectionId){
        return collectionsService.getCollectionById(collectionId);
    }

    @DeleteMapping("/{collectionId}")
    public void deleteCollection(@PathVariable Integer collectionId) {
        collectionsService.deleteCollection(collectionId);
    }

    @GetMapping("/{collectionId}/item")
    public List<ItemDTO> getItemsCollection(@PathVariable Integer collectionId){
       return collectionsService.getItemsCollection(collectionId);
    }

    @PostMapping("/{collectionId}/item")
    public CollectionDTO addItemToCollection(@RequestBody ItemDTO item, @PathVariable Integer collectionId){
        return collectionsService.addItemToCollection(collectionId, item);
    }


}
