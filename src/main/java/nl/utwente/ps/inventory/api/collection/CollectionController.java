package nl.utwente.ps.inventory.api.collection;

import jakarta.validation.Valid;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
     *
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
    @PreAuthorize("hasAuthority('Employee')")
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
    public CollectionDTO getCollection(@Valid @PathVariable Integer collectionId) {
        return collectionsService.getCollectionById(collectionId);
    }

    /**
     * Deletes a collection by its identifier
     *
     * @param collectionId the identifier of the collection
     */
    @Transactional
    @DeleteMapping("/{collectionId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void deleteCollection(@PathVariable Integer collectionId) {
        collectionsService.deleteCollection(collectionId);
    }

    @Transactional
    @PutMapping("/collection/{collectionId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void updateCollection(@PathVariable Integer collectionId, @RequestBody CollectionDTO collection) {
        collectionsService.updateCollection(collectionId, collection);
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

    @Transactional
    @DeleteMapping("/item/{itemId}")
    @PreAuthorize("hasAuthority('Employee')")
    public void deleteItemsCollection(@PathVariable Integer itemId) {
        collectionsService.deleteItem(itemId);
    }

    /**
     * Adds an item to the collection
     *
     * @param item         item to be added to the collection
     * @param collectionId identifier of the collection
     * @return the item that was added to the collection
     */
    @Transactional
    @PostMapping("/{collectionId}/item/unique")
    @PreAuthorize("hasAuthority('Employee')")
    public ItemDTO addUniqueItemToCollection(@Valid @RequestBody ItemDTO item, @PathVariable Integer collectionId) {
        return collectionsService.addUniqueItemToCollection(collectionId, item);
    }

    @Transactional
    @PutMapping("/{collectionId}/item/bulk")
    @PreAuthorize("hasAuthority('Employee')")
    public Integer addBulkItemToCollection(@PathVariable Integer collectionId, @RequestBody Integer count) {
        return collectionsService.addBulkItemsToCollection(collectionId, count);
    }

    @GetMapping("/{collectionId}/variables")
    public List<CollectionVarDTO> getVariablesCollection(@PathVariable Integer collectionId) {
        return collectionsService.getAllVariablesByCollection(collectionId);
    }

    @PutMapping("/{collectionId}/variable")
    @PreAuthorize("hasAuthority('Employee')")
    public TypeVarDTO<?> updateVariable(@PathVariable Integer collectionId, @RequestBody TypeVarDTO<?> variable) {
        return collectionsService.updateCollectionVar(collectionId, variable);
    }
}
