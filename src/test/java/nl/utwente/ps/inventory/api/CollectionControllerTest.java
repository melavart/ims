package nl.utwente.ps.inventory.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.exception.CollectionNotFoundException;
import nl.utwente.ps.inventory.api.typevar.BoolVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarIdDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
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

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        typeVarService.deleteAll();
        collectionService.deleteAll();
        categoryService.deleteAll();
    }

    public ItemCollection initNewCollection() {
        Category category = new Category(null, "Batteries");
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    public CollectionDTO initNewCollectionDTO() {
        BaseCategoryDTO category = new BaseCategoryDTO(null, "Batteries");
        return new CollectionDTO(null, "Battery",category, ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "");
    }

    @Test
    void testCollectionDTO() {
        ItemCollection collection = initNewCollection();
        CollectionDTO dto = initNewCollectionDTO();
        assertEquals(collection, collectionMapper.collectionToCollectionEntity(dto));
        assertEquals(dto, collectionMapper.collectionToCollectionDTO(collection));
    }

    @Test
    void testCollectionSaving() {
        CollectionDTO dto = initNewCollectionDTO();

        // create a new test category using api utils which makes sure the category is in the DB
        BaseCategoryDTO category = apiUtils.createCategory();
        dto.setCategory(category);

        // save the collection
        CollectionDTO savedCollection = collectionService.createCollection(dto);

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
        CollectionDTO collection = apiUtils.createItemCollection(category);

        assertEquals(collection, collectionService.getCollectionById(collection.getId()));
        assertEquals(new ArrayList<>(), typeVarService.findAllByItem(collection));

        collectionService.deleteCollection(collection.getId());
        assertThrows(CollectionNotFoundException.class,
                () -> collectionService.getCollectionById(collection.getId()));
    }

    @Test
    void testCollectionItemAdd(){
        BaseCategoryDTO category = apiUtils.createCategory();
        CollectionDTO collection = apiUtils.createItemCollection(category);

        ItemDTO item1 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item2 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);
        ItemDTO item3 = new ItemDTO(null, collection, ItemCondition.GOOD,ItemStatus.AVAILABLE);

        List<ItemDTO> items = List.of(
                collectionService.addItemToCollection(collection.getId(), item1),
                collectionService.addItemToCollection(collection.getId(), item2),
                collectionService.addItemToCollection(collection.getId(), item3)
        );

        assertEquals(items, collectionService.getItemsInCollection(collection.getId()));
    }
}

