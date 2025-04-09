package nl.utwente.ps.inventory.api.collection;

import jakarta.validation.Valid;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API endpoint that deals with CRUD operations on collections
 */
@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionsService;

    /**
     * Constructor for collection controller
     * @param collectionsService service that does the CRUD operations
     */
    public CollectionController(CollectionService collectionsService) {
        this.collectionsService = collectionsService;
    }

    /**
     * Gets the list of all collections.
     *
     * @return list of all collections
     */
    @GetMapping("/")
    List<CollectionDTO> collections() {
        return collectionsService.getAll();
    }

    /**
     * Creates a new collection
     *
     * @param collection the collection to be added to the database
     * @return the collection that is created
     */
    @Transactional
    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionDTO createCollection(@Valid @RequestBody CreateCollectionDTO collection) {
        return collectionsService.createCollection(collection);
    }

    /**
     * Gets a collection by its identifier
     *
     * @param collectionId the identifier of the collection
     * @return the collection associated with the identifier
     */
    @GetMapping("/{collectionId}")
    public CollectionDTO getCollection(@Valid @PathVariable Integer collectionId){
        return collectionsService.getCollectionById(collectionId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param collectionId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{collectionId}")
    public void deleteCollection(@PathVariable Integer collectionId) {
        collectionsService.deleteCollection(collectionId);
    }

    /**
     * Gets items of a collection by identifier
     *
     * @param collectionId identifier of the collection
     * @return the list of items of the collection
     */
    @GetMapping("/{collectionId}/item")
    public List<ItemDTO> getItemsCollection(@PathVariable Integer collectionId) {
        return collectionsService.getItemsInCollection(collectionId);
    }

    /**
     * Adds an item to the collection
     *
     * @param item         item to be added to the collection
     * @param collectionId identifier of the collection
     * @return the item that was added to the collection
     */
    @Transactional
    @PostMapping("/{collectionId}/item")
    public ItemDTO addItemToCollection(@Valid @RequestBody ItemDTO item, @PathVariable Integer collectionId) {
        return collectionsService.addItemToCollection(collectionId, item);
    }

    @GetMapping("/{collectionId}/variables")
    public List<CollectionVarDTO> getVariablesCollection(@PathVariable Integer collectionId) {
        return collectionsService.getAllVariablesByCollection(collectionId);
    }

    @PutMapping("/variable")
    public TypeVarDTO<?> updateVariable(@RequestBody TypeVarDTO<?> variable) {
        return collectionsService.updateCollectionVar(variable);
    }

}
