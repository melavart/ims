package nl.utwente.ps.inventory.api;


import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.category.VariableDTO;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.BoolVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.ItemCollection;
import nl.utwente.ps.inventory.database.ItemCondition;
import nl.utwente.ps.inventory.database.ItemStatus;
import nl.utwente.ps.inventory.database.VariableType;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CollectionControllerTest {
    private static final String API = "/api/collection/";
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;
    @Autowired
    private CollectionService collectionService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CollectionMapper collectionMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private TypeVarService typeVarService;
    @Autowired
    private ApiUtils apiUtils;
    @Autowired
    private ItemService itemService;

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        apiUtils.deleteAll();
    }

    @Test
    void testCollectionDTO() {
        BaseCategoryDTO category = apiUtils.createCategory();

        ItemCollection collection = apiUtils.createNewItemCollection(categoryMapper.toEntity(category));
        CollectionDTO dto = apiUtils.createNewCollectionDTO(category);
        assertEquals(collection, collectionMapper.collectionToCollectionEntity(dto));
        assertEquals(dto, collectionMapper.collectionToCollectionDTO(collection));
    }

    @Test
    void testCollectionSaving() {
        CollectionDTO dto = apiUtils.createNewCollectionDTO(apiUtils.createCategory());
        CreateCollectionDTO createCol = collectionMapper.collectionDTOToCreateCollectionDTO(dto);
        createCol.setCategoryId(dto.getCategory().getId());
        createCol.setVariables(new HashSet<>());
        System.out.println(createCol);
        // save the collection
        CollectionDTO savedCollection = collectionService.createCollection(createCol);

        assertNotNull(savedCollection.getId());
        assertEquals(dto.getName(), savedCollection.getName());
        assertEquals(dto.getType(), savedCollection.getType());
        assertEquals(3, savedCollection.getTotalQuantity());
        assertEquals(3, savedCollection.getAvailableQuantity());
        assertEquals(dto.getDescription(), savedCollection.getDescription());
        assertEquals(dto.getVendor(), savedCollection.getVendor());
        assertEquals(dto.getRoom(), savedCollection.getRoom());
        assertEquals(dto.getPosition(), savedCollection.getPosition());
        CollectionDTO actualCollection = collectionService.getCollectionById(savedCollection.getId());
        assertEquals(savedCollection,actualCollection );

    }

    @Test
    void testCollectionVariableUpdate() {

        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        assertEquals(collection, collectionService.getCollectionById(collection.getId()));
        assertEquals(new ArrayList<>(), typeVarService.findAllByItem(collection));

        collectionService.deleteCollection(collection.getId());
        assertThrows(CollectionNotFoundException.class,
                () -> collectionService.getCollectionById(collection.getId()));
    }

    @Test
    void testCollectionItemAdd() {
        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO item3 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);

        List<ItemDTO> items = List.of(
                collectionService.addUniqueItemToCollection(collection.getId(), item1),
                collectionService.addUniqueItemToCollection(collection.getId(), item2),
                collectionService.addUniqueItemToCollection(collection.getId(), item3)
        );

        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));
        assertEquals(3, collection.getTotalQuantity());
    }

    @Test
    void testCollectionItemRemove() {
        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO item3 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);

        ItemDTO createdItem1 = collectionService.addUniqueItemToCollection(collection.getId(), item1);
        ItemDTO createdItem2 = collectionService.addUniqueItemToCollection(collection.getId(), item2);
        ItemDTO createdItem3 = collectionService.addUniqueItemToCollection(collection.getId(), item3);

        itemService.deleteItem(createdItem1.getId());
        List<ItemDTO> items = List.of(createdItem2, createdItem3);
        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));

    }

    @Test
    void testCollectionItemUpdate() {
        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD, ItemStatus.AVAILABLE);
        ItemDTO createdItem1 = collectionService.addUniqueItemToCollection(collection.getId(), item1);
        List<ItemDTO> items = List.of(createdItem1);
        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));

        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.BROKEN, ItemStatus.AVAILABLE);
        itemService.updateItem(createdItem1.getId(), item2);
        item2.setId(createdItem1.getId());
        item2.setItemCollection(createdItem1.getItemCollection());
        List<ItemDTO> updated = List.of(item2);
        assertNotEquals(items, collectionService.getItemsInCollection(collection.getId()));
        assertEquals(new ArrayList<>(updated), collectionService.getItemsInCollection(collection.getId()));
    }

    @Test
    void testAddRemoveVariable() {
        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        VariableDTO variable = apiUtils.createVariable(category, VariableType.BOOL);

        TypeVarDTO<?> typeVar = new BoolVarDTO(true);

        TypeVarDTO<?> result = typeVarService.createTypeVar(collection, variable, typeVar);

        assertEquals(List.of(result), typeVarService.findAllByItem(collection));
    }
}

