package nl.utwente.ps.inventory.api.collection;

import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.exception.CollectionAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarIdDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.mappers.ItemMapper;
import nl.utwente.ps.inventory.mappers.TypeVarMapper;
import nl.utwente.ps.inventory.repository.CollectionRepository;
import nl.utwente.ps.inventory.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final ItemMapper itemMapper;
    private final CollectionMapper collectionMapper;
    private final ItemRepository itemRepository;
    private final TypeVarService typeVarService;
    private final CategoryService categoryService;

    public CollectionService(CollectionRepository collectionRepository, ItemMapper itemMapper, CollectionMapper collectionMapper, ItemRepository itemRepository, TypeVarService typeVarService, CategoryService categoryService) {
        this.collectionRepository = collectionRepository;
        this.itemMapper = itemMapper;
        this.collectionMapper = collectionMapper;
        this.itemRepository = itemRepository;
        this.typeVarService = typeVarService;
        this.categoryService = categoryService;
    }
    @Transactional
    public List<CollectionDTO> getAll() {
        return collectionMapper.collectionToDTOList(collectionRepository.findAll());
    }

    public CollectionDTO getCollectionById(Integer collectionId){
         Optional<ItemCollection> collection = collectionRepository.findById(collectionId);
         return collectionMapper.collectionToCollectionDTO(collection.orElseThrow(() -> new CollectionNotFoundException(collectionId)));
    }

    @Transactional
    public void deleteCollection(Integer collectionId){
        collectionRepository.deleteById(collectionId);
    }

    @Transactional
    public CollectionDTO createCollection(CollectionDTO collection){
        ItemCollection newCollection = collectionMapper.collectionToCollectionEntity(collection);
        if (collection.getId() != null && collectionRepository.existsByName(collection.getName())) {
            throw new CollectionAlreadyExistsException("Collection with ID " + collection.getId() + " already exists.");
        }
        return collectionMapper.collectionToCollectionDTO(collectionRepository.save(newCollection));
    }
    @Transactional
    public List<ItemDTO> getItemsInCollection(Integer collectionId) {
        ItemCollection collection = collectionRepository.findById(collectionId).orElseThrow(() -> new CollectionNotFoundException(collectionId));

        return itemRepository.getAllByItemCollection(collection).stream().map(itemMapper::itemToItemDTO).toList();
    }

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

    @Transactional
    public void deleteAll(){
        itemRepository.deleteAll();
        collectionRepository.deleteAll();
    }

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


