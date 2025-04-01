package nl.utwente.ps.inventory.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.category.*;
import nl.utwente.ps.inventory.api.collection.*;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.BoolVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.*;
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

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CollectionControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    private static final String API = "/api/collection/";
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

        ItemCollection collection = apiUtils.createNewItemCollection(categoryMapper.categoryDTOtoCategory(category));
        BaseCollectionDTO dto = apiUtils.createNewCollectionDTO(category);
        assertEquals(collection, collectionMapper.collectionToCollectionEntity(dto));
        assertEquals(dto, collectionMapper.collectionToCollectionDTO(collection));
    }

    @Test
    void testCollectionSaving() {
        BaseCollectionDTO dto = apiUtils.createNewCollectionDTO(apiUtils.createCategory());
        CollectionDTO col = collectionMapper.collectionToCollectionVarDTO(dto);
        System.out.println(dto.getAvailableQuantity());
        System.out.println(col.getAvailableQuantity());
        // save the collection
        BaseCollectionDTO savedCollection = collectionService.createCollection(col);

        assertNotNull(savedCollection.getId());
        assertEquals(dto.getName(),savedCollection.getName());
        assertEquals( dto.getType(),savedCollection.getType());
        assertEquals(dto.getCategory(),savedCollection.getCategory());
        assertEquals(dto.getTotalQuantity(),savedCollection.getTotalQuantity());
        assertEquals(dto.getAvailableQuantity(),savedCollection.getAvailableQuantity());
        assertEquals(dto.getDescription(),savedCollection.getDescription());
        assertEquals(dto.getVendor(),savedCollection.getVendor());
        assertEquals(dto.getRoom(),savedCollection.getRoom());
        assertEquals(dto.getPosition(),savedCollection.getPosition());

        assertEquals(savedCollection,collectionService.getCollectionById(savedCollection.getId()));

    }

    @Test
    void testCollectionVariableUpdate() {

        BaseCategoryDTO category = apiUtils.createCategory();
        BaseCollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        assertEquals(collection, collectionService.getCollectionById(collection.getId()));
        assertEquals(new ArrayList<>(), typeVarService.findAllByItem(collection));

        collectionService.deleteCollection(collection.getId());
        assertThrows(CollectionNotFoundException.class,
                () -> collectionService.getCollectionById(collection.getId()));
    }

    @Test
    void testCollectionItemAdd(){
        BaseCategoryDTO category = apiUtils.createCategory();
        BaseCollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item3 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);

        List<ItemDTO> items = List.of(
                collectionService.addItemToCollection(collection.getId(), item1),
                collectionService.addItemToCollection(collection.getId(), item2),
                collectionService.addItemToCollection(collection.getId(), item3)
        );

        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));
        assertEquals(collection.getTotalQuantity(),3);
    }
    @Test
    void testCollectionItemRemove(){
        BaseCategoryDTO category = apiUtils.createCategory();
        BaseCollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item3 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);

        ItemDTO createdItem1 = collectionService.addItemToCollection(collection.getId(), item1);
        ItemDTO createdItem2 = collectionService.addItemToCollection(collection.getId(), item2);
        ItemDTO createdItem3 = collectionService.addItemToCollection(collection.getId(), item3);

        itemService.deleteItem(createdItem1.getId());
        List<ItemDTO> items = List.of(createdItem2, createdItem3);
        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));

    }
    @Test
    void testCollectionItemUpdate(){
        BaseCategoryDTO category = apiUtils.createCategory();
        BaseCollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO createdItem1 = collectionService.addItemToCollection(collection.getId(), item1);
        List<ItemDTO> items = List.of(createdItem1);
        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));

        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.BROKEN,ItemStatus.UNAVAILABLE);
        itemService.updateItem(createdItem1.getId(), item2);
        item2.setId(createdItem1.getId());
        List<ItemDTO> updated = List.of(item2);
        assertNotEquals(items, collectionService.getItemsInCollection(collection.getId()));
        assertEquals(updated, collectionService.getItemsInCollection(collection.getId()));
    }
    @Test
    void testAddRemoveVariable(){
        BaseCategoryDTO category = apiUtils.createCategory();
        BaseCollectionDTO collection = apiUtils.createItemCollectionDTO(category);

        VariableDTO variable = apiUtils.createVariable(category, VariableType.BOOL);

        TypeVarDTO<?> typeVar = new BoolVarDTO(true);

        TypeVarDTO<?> result = typeVarService.createTypeVar(collection, variable, typeVar);

        assertEquals(List.of(result), typeVarService.findAllByItem(collection));
    }
}

