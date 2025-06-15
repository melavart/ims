package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.category.VariableService;
import nl.utwente.ps.inventory.api.exception.*;
import nl.utwente.ps.inventory.api.projects.ProjectDTO;
import nl.utwente.ps.inventory.api.projects.ProjectService;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarIdDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ProjectMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
    private final TypeVarMapper typeVarMapper;
    private final VariableService variableService;
    private final ProjectService projectService;
    private final ProjectMapper projectMapper;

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
    public CollectionService(CollectionRepository collectionRepository, CollectionMapper collectionMapper, ItemService itemService, TypeVarService typeVarService, CategoryService categoryService, CategoryMapper categoryMapper, TypeVarMapper typeVarMapper, VariableService variableService, ProjectService projectService, ProjectMapper projectMapper) {
        this.collectionRepository = collectionRepository;
        this.collectionMapper = collectionMapper;
        this.itemService = itemService;
        this.typeVarService = typeVarService;
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
        this.typeVarMapper = typeVarMapper;
        this.variableService = variableService;
        this.projectService = projectService;
        this.projectMapper = projectMapper;
    }

    /**
     * Gets all the collections in the database
     *
     * @return a list of collections in the database
     */
    @Transactional
    public List<CollectionDTO> getAll() {
        return collectionMapper.collectionToDTOList(collectionRepository.findAll());
    }

    /**
     * Gets a collection by its identifier
     *
     * @param collectionId id of the collection
     * @return a collection data transfer object with id 'collectionId'
     */
    @Transactional
    public CollectionDTO getCollectionById(Integer collectionId) {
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
     *
     * @param collectionWithVars the collection to be added to the database
     * @return created collection
     */
    @Transactional
    public CollectionDTO createCollection(CreateCollectionDTO collectionWithVars) {
        List<CollectionVarDTO> vars = checkVariables(collectionWithVars.getVariables());
        CollectionDTO collectionDTO = buildCollection(collectionWithVars);

        Integer itemCount = collectionDTO.getTotalQuantity();
        collectionDTO.setTotalQuantity(0);
        collectionDTO.setAvailableQuantity(0);
        checkCollection(collectionDTO);
        ItemCollection newCollection = collectionMapper.collectionToCollectionEntity(collectionDTO);
        CollectionDTO saved = collectionMapper.collectionToCollectionDTO(collectionRepository.save(newCollection));
        setQuantities(collectionDTO, saved, itemCount);
        addVariableList(saved, vars);
        collectionDTO.setId(saved.getId());
        updateEntireCollection(saved.getId(), collectionDTO);
        return collectionDTO;
    }

    /**
     * Builds the collection by checking whether category exists, the project exists if given
     *
     * @param collectionWithVars initial collection to be checked
     * @return the collection after being checked with the category set
     */
    public CollectionDTO buildCollection(CreateCollectionDTO collectionWithVars) {
        CollectionDTO collection = collectionMapper.createDTOtoCollectionDTO(collectionWithVars);
        BaseCategoryDTO categoryDTO = categoryService.getCategoryById(collectionWithVars.getCategoryId());
        if (collectionWithVars.getProjectId() != null) {
            ProjectDTO projectDTO = projectService.getProjectById(collectionWithVars.getProjectId());
            collection.setProject(projectDTO);
        }
        collection.setCategory(categoryDTO);
        return collection;
    }

    /**
     * Updates an entire collection. Used by other services
     *
     * @param id                identifier of the collection
     * @param updatedCollection the collection already updated to be stored instead of the existing one
     */
    @Transactional
    public void updateEntireCollection(Integer id, CollectionDTO updatedCollection) {
        // validate the collection

        collectionMapper.collectionToCollectionDTO(collectionRepository.findById(id)
                .map(existingCollection -> {
                    existingCollection.setCategory(categoryMapper.toEntity(updatedCollection.getCategory()));
                    existingCollection.setType(updatedCollection.getType());
                    existingCollection.setProject(projectMapper.projectDTOToProject(updatedCollection.getProject()));
                    existingCollection.setName(updatedCollection.getName());
                    existingCollection.setTotalQuantity(updatedCollection.getTotalQuantity());
                    existingCollection.setPosition(updatedCollection.getPosition());
                    existingCollection.setRoom(updatedCollection.getRoom());
                    existingCollection.setVendor(updatedCollection.getVendor());
                    existingCollection.setTotalQuantity(updatedCollection.getTotalQuantity());
                    existingCollection.setAvailableQuantity(updatedCollection.getAvailableQuantity());
                    existingCollection.setDescription(updatedCollection.getDescription());

                    checkCollection(collectionMapper.collectionToCollectionDTO(existingCollection));
                    return collectionRepository.save(existingCollection);
                })
                .orElseThrow(() -> new CollectionNotFoundException("Collection with ID " + id + " not found")));

    }

    /**
     * Adds unique items to a collection using ItemRepository. This gets called if the collection type is UNIQUE.
     * It means that each item needs a specific identifier and their state and condition should be monitored.
     *
     * @param collection collection to add the items to
     * @param itemCount  the number of items to add
     * @return a list of added items
     */
    public List<ItemDTO> addItems(CollectionDTO collection, Integer itemCount) {
        List<ItemDTO> items = new ArrayList<>();

        ItemDTO item = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        for (int i = 0; i < itemCount; i++) {
            items.add(itemService.createItem(item));
        }

        return items;
    }

    /**
     * Checks whether the variables in the list have the same type as the variables inside the category of the current collection.
     * The method will just skip the incorrect variables.
     *
     * @param variables A set of variables and their values for this particular collection
     * @return a list of correct variables
     */
    public List<CollectionVarDTO> checkVariables(Set<CollectionVarDTO> variables) {
        List<CollectionVarDTO> vars = new ArrayList<>();
        variables.forEach(collectionVarDTO -> {
            Integer varId = collectionVarDTO.getTypeVar().getId().getVariableId();
            VariableDTO associatedVar = variableService.getVariableById(varId);
            VariableType type = associatedVar.getType();
            if (type.getValue().equals(collectionVarDTO.getTypeVar().getType()) && type.isValidValue(collectionVarDTO.getTypeVar().getValue())) {
                vars.add(collectionVarDTO);
            }
        });
        return vars;
    }

    /**
     * Adds list of variables to a collection using VariableService and TypeVarService
     *
     * @param collection collection that the variables should be added to
     * @param variables  variables to add to the collection
     */

    public void addVariableList(CollectionDTO collection, List<CollectionVarDTO> variables) {
        for (CollectionVarDTO colVar : variables) {
            Integer varId = colVar.getTypeVar().getId().getVariableId();
            VariableDTO variable = variableService.getVariableById(varId);

            // set the type var ID
            colVar.getTypeVar().setId(new TypeVarIdDTO(collection.getId(), varId));

            typeVarService.createTypeVar(collection, variable, colVar.getTypeVar());

        }
    }


    /**
     * Sets the correct quantities of items depending on item collection type
     * If the collection is INFINITE, meaning the count of items is not specified, then the
     * Else if the collection is UNIQUE or BULK the quantity shall be set by user.
     *
     * @param newCollectionDTO the collection that the entity will be updated to
     * @param saved            already existing collection that was saved in the database
     * @param itemCount        the amount of items provided by user
     */
    public void setQuantities(CollectionDTO newCollectionDTO, CollectionDTO saved, Integer itemCount) {
        if (newCollectionDTO.getType() == ItemCollectionType.UNIQUE) {
            addItems(saved, itemCount);
        }
        if (itemCount == null || itemCount < 0) {
            newCollectionDTO.setAvailableQuantity(Integer.MAX_VALUE);
            newCollectionDTO.setTotalQuantity(Integer.MAX_VALUE);
        } else {
            newCollectionDTO.setTotalQuantity(itemCount);
            newCollectionDTO.setAvailableQuantity(itemCount);
        }
    }

    @Transactional
    public void checkCollection(CollectionDTO collection) {
        CollectionDTO collectionWithName = getByName(collection.getName());

        if (collectionWithName != null && (collection.getId() == null || !collection.getId().equals(getByName(collection.getName()).getId()))) {
            throw new CollectionAlreadyExistsException(collection.getName());

        }
        if (!categoryService.categoryExists(collection.getCategory().getId())) {
            throw new CategoryNotFoundException(collection.getCategory().getId());
        } else if (collection.getProject() != null) {
            if (!projectService.existsProjectById(collection.getProject().getId())) {
                throw new ProjectNotFoundException(collection.getProject().getName());
            }
        } else if (collection.getTotalQuantity() < collection.getAvailableQuantity()) {
            throw new InvalidCollectionException("The total quantity cannot be less then the available quantity.");
        }

    }

    /**
     * Get a collection by its name
     *
     * @param name the collection name
     * @return the collection with the given name or null
     */
    @Transactional
    public CollectionDTO getByName(String name) {
        Optional<ItemCollection> collection = collectionRepository.findByName(name);
        return collection.map(collectionMapper::collectionToCollectionDTO).orElse(null);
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
        CollectionDTO dto = collectionMapper.collectionToCollectionDTO(collection);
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
    public ItemDTO addUniqueItemToCollection(Integer collectionId, ItemDTO item) {
        CollectionDTO collection = getCollectionById(collectionId);

        if (collection.getType() != ItemCollectionType.UNIQUE) {
            throw new InvalidCollectionTypeException("Cannot add a unique item to a collection of type " + collection.getType());
        }

        collection.setTotalQuantity(collection.getTotalQuantity() + 1);
        collection.setAvailableQuantity(collection.getAvailableQuantity() + 1);
        collection = updateCollectionQuantities(collectionId, collection);

        // set ID to null, and set the collection
        item.setId(null);
        item.setItemCollection(collection);

        return itemService.createItem(item);
    }

    @Transactional
    public Integer addBulkItemsToCollection(Integer collectionId, Integer count) {
        CollectionDTO collection = getCollectionById(collectionId);

        if (collection.getType() != ItemCollectionType.BULK) {
            throw new InvalidCollectionTypeException("Cannot add bulk items to a collection of type " + collection.getType());
        }

        collection.setAvailableQuantity(collection.getAvailableQuantity() + count);
        collection.setTotalQuantity(collection.getTotalQuantity() + count);
        updateCollectionQuantities(collectionId, collection);
        return collection.getTotalQuantity();
    }

    @Transactional
    public void deleteItem(Integer itemId) {
        itemService.deleteItem(itemId);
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
     * Updates and saves an existing hardware item.
     *
     * @param id                the identifier of the item
     * @param updatedCollection the updated item that should be saved
     */
    @Transactional
    public void updateCollection(Integer id, CollectionDTO updatedCollection) {
        collectionMapper.collectionToCollectionDTO(collectionRepository.findById(id)
                .map(existingCollection -> {
                    existingCollection.setProject(projectMapper.projectDTOToProject(updatedCollection.getProject()));
                    existingCollection.setName(updatedCollection.getName());
                    existingCollection.setPosition(updatedCollection.getPosition());
                    existingCollection.setRoom(updatedCollection.getRoom());
                    existingCollection.setVendor(updatedCollection.getVendor());
                    existingCollection.setDescription(updatedCollection.getDescription());

                    checkCollection(collectionMapper.collectionToCollectionDTO(existingCollection));
                    return collectionRepository.save(existingCollection);
                })
                .orElseThrow(() -> new CollectionNotFoundException("Collection with ID " + id + " not found")));

    }

    /**
     * update the total and available quantity of a collection
     *
     * @param id                the collection id
     * @param updatedCollection the collection with the updated values
     * @return the updated collection
     */
    @Transactional
    CollectionDTO updateCollectionQuantities(Integer id, CollectionDTO updatedCollection) {

        return collectionMapper.collectionToCollectionDTO(collectionRepository.findById(id)
                .map(existingCollection -> {
                    existingCollection.setTotalQuantity(updatedCollection.getTotalQuantity());
                    existingCollection.setAvailableQuantity(updatedCollection.getAvailableQuantity());

                    checkCollection(collectionMapper.collectionToCollectionDTO(existingCollection));
                    return collectionRepository.save(existingCollection);
                })
                .orElseThrow(() -> new CollectionNotFoundException("Collection with ID " + id + " not found")));

    }

    /**
     * Gets all the variables (name, type and value) for a specific collection
     *
     * @param collectionId identifier of the collection
     * @return a list of all variables with values in a collection
     */
    @Transactional
    public List<CollectionVarDTO> getAllVariablesByCollection(Integer collectionId) {
        CollectionDTO collection = getCollectionById(collectionId);
        List<TypeVarDTO<?>> typeVars = typeVarService.findAllByItem(collection);
        List<CollectionVarDTO> collectionVars = new ArrayList<>();
        for (TypeVarDTO<?> typeVar : typeVars) {
            TypeVar<?> entity = typeVarMapper.generalTypeVarToEntity(typeVar);
            Variable var = entity.getVariable();
            VariableDTO dto = variableService.getVariableById(var.getId());
            CollectionVarDTO collectionVar = new CollectionVarDTO(dto.getName(), typeVar);
            collectionVars.add(collectionVar);
        }
        return collectionVars;
    }

    /**
     * Updates the available quantity of a collection
     *
     * @param collectionId identifier of the collection
     * @param quantity     quantity to be set as available quantity of the collection
     */
    @Transactional
    public void updateCollectionAvailableQuantity(Integer collectionId, Integer quantity) {
        CollectionDTO collection = getCollectionById(collectionId);
        collection.setAvailableQuantity(quantity);
        updateCollection(collectionId, collection);
    }

    /**
     * Updates the value of a variable for a specific collection
     *
     * @param collectionId identifier od the collection
     * @param variable     variable to be set
     * @return the variable updated
     */
    @Transactional
    public TypeVarDTO<?> updateCollectionVar(Integer collectionId, TypeVarDTO<?> variable) {
        CollectionDTO collection = getCollectionById(collectionId);
        return typeVarService.updateTypeVar(variable.getId(), variable, collection);
    }

}


