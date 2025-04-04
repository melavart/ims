package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.category.VariableService;
import nl.utwente.ps.inventory.api.exception.CategoryNotFoundException;
import nl.utwente.ps.inventory.api.exception.CollectionAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarIdDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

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
    private final CollectionMapper collectionMapper;
    private final ItemService itemService;
    private final TypeVarService typeVarService;
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    /**
     * Constructor of a service for handling operations with a service
     *
     * @param collectionRepository the local repository of the collections
     * @param collectionMapper     mapper to handle the transformations between data transfer object and entity for the collection
     * @param itemService          the local repository of the items
     * @param typeVarService       service that handles CRUD operations of the variables
     * @param categoryService      service that handles CRUD operations of the categories
     * @param categoryMapper       mapper to handle the transformations between data transfer object and entity for the category
     */
    public CollectionService(CollectionRepository collectionRepository, CollectionMapper collectionMapper, ItemService itemService, TypeVarService typeVarService, CategoryService categoryService, CategoryMapper categoryMapper, TypeVarMapper typeVarMapper, VariableService variableService) {
        this.collectionRepository = collectionRepository;
        this.collectionMapper = collectionMapper;
        this.itemService = itemService;
        this.typeVarService = typeVarService;
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
        this.typeVarMapper = typeVarMapper;
        this.variableService = variableService;
    }

    /**
     * Gets all the collections in the database
     *
     * @return a list of collections in the database
     */
    @Transactional
    public List<BaseCollectionDTO> getAll() {
        return collectionMapper.collectionToDTOList(collectionRepository.findAll());
    }

    public BaseCollectionDTO getCollectionById(Integer collectionId) {
        Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
        return collectionMapper.collectionToCollectionDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
    }

    /**
     * Delete a collection by identifier
     *
     * @param collectionId the identifier of the collection
     */
    @Transactional
    public void deleteCollection(Integer collectionId) {
        collectionRepository.deleteById(collectionId);
    }

    /**
     * Creates a new collection into the database
     * @param collectionWithVars the collection to be added to the database
     * @return created collection
     */
    @Transactional
    public BaseCollectionDTO createCollection(CollectionDTO collectionWithVars) {
        //TODO deal with the variables, idk what type of variables i am getting
        BaseCollectionDTO collection = collectionMapper.varToCollectionDTO(collectionWithVars);
        Integer itemCount = collection.getTotalQuantity();
        collection.setTotalQuantity(0);
        collection.setAvailableQuantity(0);
        checkCollection(collection);
        ItemCollection newCollection = collectionMapper.collectionToCollectionEntity(collection);
        BaseCollectionDTO saved = collectionMapper.collectionToCollectionDTO(collectionRepository.save(newCollection));
        if (collection.getType() == ItemCollectionType.UNIQUE) {
            addItems(saved, itemCount);
        }
        if (itemCount == null) {
            collection.setAvailableQuantity(Integer.MAX_VALUE);
            collection.setTotalQuantity(Integer.MAX_VALUE);
        } else {
            collection.setTotalQuantity(itemCount);
            collection.setAvailableQuantity(itemCount);
        }
        collection.setId(saved.getId());
        updateCollection(saved.getId(), collection);

        return collection;
    }

    public void addItems(BaseCollectionDTO collection, Integer itemCount) {
        ItemDTO item = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        IntStream.range(0, itemCount).forEach(i -> itemService.createItem(item));
    }

    public void checkCollection(BaseCollectionDTO collection) {
        if (collectionRepository.existsByName(collection.getName())) {
            throw new CollectionAlreadyExistsException("Collection with name " + collection.getName() + " already exists.");
        } else if (!categoryService.categoryExists(collection.getCategory().getId())) {
            throw new CategoryNotFoundException(collection.getCategory().getId());
        }
    }

    /**
     * Gets all items of a collection
     *
     * @param collectionId identifier of the collection
     * @return a list of items of a collection
     */
    @Transactional
    public List<ItemDTO> getItemsInCollection(Integer collectionId) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));
        BaseCollectionDTO dto = collectionMapper.collectionToCollectionDTO(collection);
        return itemService.getItemsByCollection(dto);
    }

    /**
     * Adds a new item to a collection
     *
     * @param collectionId the identifier of the collection
     * @param item         the item to be added to the collection
     * @return the item added
     */
    @Transactional
    public ItemDTO addItemToCollection(Integer collectionId, ItemDTO item) {
        BaseCollectionDTO collection = getCollectionById(collectionId);
        collection.setTotalQuantity(collection.getTotalQuantity() + 1);
        collection.setAvailableQuantity(collection.getAvailableQuantity() + 1);

        // set ID to null, and set the collection
        item.setId(null);
        item.setItemCollection(collection);

        return itemService.createItem(item);
    }

    /**
     * Updates a specific column (e.g., availableQuantity) of a collection in the database.
     * @param collectionId the identifier of the collection
     * @param availableQuantity the new value for the availableQuantity column
     * @return the updated collection
     */
    @Transactional
    public CollectionDTO updateCollectionAvailableQuantity(Integer collectionId, Integer availableQuantity) {
        // Retrieve the collection entity
        ItemCollection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));

        // Update the specific column
        collection.setAvailableQuantity(availableQuantity);

        // Save the updated entity
        ItemCollection updatedCollection = collectionRepository.save(collection);

        // Return the updated DTO
        return collectionMapper.collectionToCollectionDTO(updatedCollection);
    }

    /**
     * Deletes all items in the repository
     */
    @Transactional
    public void deleteAll() {
        itemService.deleteAll();
        collectionRepository.deleteAll();
    }

    /**
     * Adds a variable to a collection
     *
     * @param collectionId the identifier of the collection
     * @param variableId   the identifier of the variable to be added
     * @param typeVar      the type of the variable to be added
     * @return a type variable added to a collection
     */
    @Transactional
    public TypeVarDTO<?> addVariableToCollection(Integer collectionId, Integer variableId, TypeVarDTO<?> typeVar) {
        // retrieve the collection and variable
        BaseCollectionDTO collection = getCollectionById(collectionId);
        VariableDTO variable = categoryService.getVariableById(collection.getCategory(), variableId);

        // set the type var ID
        typeVar.setId(new TypeVarIdDTO(collectionId, variableId));

        typeVar = typeVarService.createTypeVar(collection, variable, typeVar);

        return typeVar;
    }


    /**
     * Updates and saves an existing hardware item.
     *
     * @param id                the identifier of the item
     * @param updatedCollection the updated item that should be saved
     */
    @Transactional
    public void updateCollection(Integer id, BaseCollectionDTO updatedCollection) {
        collectionMapper.collectionToCollectionDTO(collectionRepository.findById(id)
                .map(existingCollection -> {
                    existingCollection.setCategory(categoryMapper.categoryDTOtoCategory(updatedCollection.getCategory()));
                    existingCollection.setType(updatedCollection.getType());
                    existingCollection.setName(updatedCollection.getName());
                    existingCollection.setTotalQuantity(updatedCollection.getTotalQuantity());
                    existingCollection.setPosition(updatedCollection.getPosition());
                    existingCollection.setRoom(updatedCollection.getRoom());
                    existingCollection.setVendor(updatedCollection.getVendor());
                    existingCollection.setTotalQuantity(updatedCollection.getTotalQuantity());
                    existingCollection.setAvailableQuantity(updatedCollection.getAvailableQuantity());
                    existingCollection.setDescription(updatedCollection.getDescription());
                    return collectionRepository.save(existingCollection);
                })
                .orElseThrow(() -> new CollectionNotFoundException("Collection with ID " + id + " not found")));
    }

    public List<CollectionVarDTO> getAllVariablesByCollection(Integer collectionId) {
        BaseCollectionDTO collection = getCollectionById(collectionId);
        List<TypeVarDTO<?>> typeVars = typeVarService.findAllByItem(collection);
        List<CollectionVarDTO> collectionVars = new ArrayList<>();
        for (TypeVarDTO<?> typeVar : typeVars) {
            TypeVar<?> entity = typeVarMapper.generalTypeVarToEntity(typeVar);
            Variable var = entity.getVariable();
            VariableDTO dto = variableService.geVariableById(var.getId());
            CollectionVarDTO collectionVar = new CollectionVarDTO(dto.getName(), typeVar);
            collectionVars.add(collectionVar);
        }
        return collectionVars;
    }

    /**
     * Updates a specific column (e.g., availableQuantity) of a collection in the database.
     *
     * @param collectionId      the identifier of the collection
     * @param availableQuantity the new value for the availableQuantity column
     * @return the updated collection
     */
    @Transactional
    public BaseCollectionDTO updateCollectionAvailableQuantity(Integer collectionId, Integer availableQuantity) {
        // Retrieve the collection entity
        ItemCollection collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new CollectionNotFoundException(collectionId));

        // Update the specific column
        collection.setAvailableQuantity(availableQuantity);

        // Save the updated entity
        ItemCollection updatedCollection = collectionRepository.save(collection);

        // Return the updated DTO
        return collectionMapper.collectionToCollectionDTO(updatedCollection);
    }

}


