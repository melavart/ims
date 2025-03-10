package nl.utwente.ps.inventory.api.collection;


import java.util.List;
import nl.utwente.ps.inventory.database.ItemCollection;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/collections")
public class CollectionsController {

    private final CollectionsService collectionsService;

    public CollectionsController(CollectionsService collectionsService) { this.collectionsService = collectionsService; }


    @GetMapping("/")
    List<ItemCollection> collections() {
        return collectionsService.getAll();
    }

    @PostMapping("/")
    public ItemCollection createCollection(@RequestBody ItemCollection collection) {
        return collectionsService.createCollection(collection)
    }

}
