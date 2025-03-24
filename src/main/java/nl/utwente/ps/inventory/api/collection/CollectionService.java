package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.exception.CollectionAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarIdDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCollectionType;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import nl.utwente.ps.inventory.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service that handles CRUD operations (creating, retrieving, updating and deleting) for collections.
 * A collection can have two types: BULK and UNIQUE.
 * A collection of type BULK has multiple items that do not need to be identified separately. Examples of this includes
 * wires and batteries of same type
 * A collection of type unique represents one item. This includes items that are identified separately
 */
@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final ItemMapper itemMapper;
    private final CollectionMapper collectionMapper;
    private final ItemRepository itemRepository;
    private final TypeVarService typeVarService;
    private final CategoryService categoryService;

    /**
     * Constructor of a service for handling operations with a service
     * @param collectionRepository the local repository of the collections
     * @param itemMapper mapper to handle the transformations between data transfer object and entity for the item
     * @param collectionMapper mapper to handle the transformations between data transfer object and entity for the collection
     * @param itemRepository the local repository of the items
     * @param typeVarService service that handles CRUD operations of the variables
     * @param categoryService service that handles CRUD operations of the categories
     */
    public CollectionService(CollectionRepository collectionRepository, ItemMapper itemMapper, CollectionMapper collectionMapper, ItemRepository itemRepository, TypeVarService typeVarService, CategoryService categoryService) {
        this.collectionRepository = collectionRepository;
        this.itemMapper = itemMapper;
        this.collectionMapper = collectionMapper;
        this.itemRepository = itemRepository;
        this.typeVarService = typeVarService;
        this.categoryService = categoryService;
    }

    /**
     * Gets all the collections in the database
     * @return a list of collections in the database
     */
    @Transactional
    public List<CollectionDTO> getAll() {
        return collectionMapper.collectionToDTOList(collectionRepository.findAll());
    }

    public CollectionDTO getCollectionById(Integer collectionId){
         Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
         return collectionMapper.collectionToCollectionDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
    }

    /**
     * Delete a collection by identifier
     * @param collectionId the identifier of the collection
     */
    @Transactional
    public void deleteCollection(Integer collectionId){
        collectionRepository.deleteById(collectionId);
    }

    /**
     * Creates a new collection into the database
     * @param collection the collection to be added to the database
     * @return created collection
     */
    @Transactional
    public CollectionDTO createCollection(CollectionDTO collection){
        if (collection.getType() == ItemCollectionType.UNIQUE) {
            collection.setTotalQuantity(1);
            collection.setAvailableQuantity(1);
        }
        else {
            collection.setAvailableQuantity(collection.getTotalQuantity());
        }
        ItemCollection newCollection = collectionMapper.collectionToCollectionEntity(collection);
        if (collection.getId() != null && collectionRepository.existsByName(collection.getName())) {
            throw new CollectionAlreadyExistsException("Collection with ID " + collection.getId() + " already exists.");
        }
        return collectionMapper.collectionToCollectionDTO(collectionRepository.save(newCollection));
    }

    /**
     * Gets all items of a collection
     * @param collectionId identifier of the collection
     * @return a list of items of a collection
     */
    @Transactional
    public List<ItemDTO> getItemsInCollection(Integer collectionId) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));

        return itemRepository.getAllByItemCollection(collection).stream().map(itemMapper::itemToItemDTO).toList();
    }

    /**
     * Adds a new item to a collection
     * @param collectionId the identifier of the collection
     * @param item the item to be added to the collection
     * @return the item added
     */
    @Transactional
    public ItemDTO addItemToCollection(Integer collectionId, ItemDTO item) {
        CollectionDTO collection = getCollectionById(collectionId);

        // set ID to null, and set the collection
        item.setId(null);
        item.setItemCollection(collection);

        // store the new item
        item = itemMapper.itemToItemDTO(itemRepository.save(itemMapper.itemToItemEntity(item)));
        return item;
    }

    /**
     * Deletes all items in the repository
     */
    @Transactional
    public void deleteAll(){
        itemRepository.deleteAll();
        collectionRepository.deleteAll();
    }

    /**
     * Adds a variable to a collection
     * @param collectionId the identifier of the collection
     * @param variableId the identifier of the variable to be added
     * @param typeVar the type of the variable to be added
     * @return a type variable added to a collection
     */
    @Transactional
    public TypeVarDTO<?> addVariableToCollection(Integer collectionId, Integer variableId, TypeVarDTO<?> typeVar) {
        // retrieve the collection and variable
        CollectionDTO collection = getCollectionById(collectionId);
        VariableDTO variable = categoryService.getVariableById(collection.getCategory(), variableId);

        // set the type var ID
        typeVar.setId(new TypeVarIdDTO(collectionId, variableId));

        typeVar = typeVarService.createTypeVar(collection, variable, typeVar);

        return typeVar;
    }
}


