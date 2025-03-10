package nl.utwente.ps.inventory.api.collection;


import java.util.List;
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


}
