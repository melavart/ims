package nl.utwente.ps.inventory.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.collection.ItemDTO;
import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
import nl.utwente.ps.inventory.database.*;
import nl.utwente.ps.inventory.mappers.CollectionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class CollectionControllerTest {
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

    private static final String API = "/api/collection/";

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    public ItemCollection initNewCollection() {
        Category category = new Category(null, "Batteries");
        Set<TypeVar<?>> typeVars = new HashSet<>();
        Set<Item> items = new HashSet<>();
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "", typeVars, items);
    }

    public CollectionDTO initNewCollectionDTO() {
        Category category = new Category(null, "Batteries");
        Set<TypeVarDTO<?>> typeVars = new HashSet<>();
        Set<ItemDTO> items = new HashSet<>();
        return new CollectionDTO(null, category, "Battery", ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "", typeVars, items);
    }

    @Test
    public void testCollectionDTO() {
        ItemCollection collection = initNewCollection();
        CollectionDTO dto = initNewCollectionDTO();
        assertEquals(collection, collectionMapper.collectionToCollectionEntity(dto));
        assertEquals(dto, collectionMapper.collectionToCollectionDTO(collection));
    }

    @Test
    public void testCollectionSaving() {
        ItemCollection collection = initNewCollection();
        CollectionDTO dto = initNewCollectionDTO();
        BaseCategoryDTO categoryDTO = categoryMapper.categoryToBaseCategoryDTO(dto.getCategory());
        CategoryDTO cat = categoryService.createCategory(categoryDTO);
        dto.setCategory(categoryMapper.categoryDTOtoCategory(cat));

        CollectionDTO savedCollection =  collectionService.createCollection(dto);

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
        assertEquals(dto.getVariables(),savedCollection.getVariables());
        assertEquals(dto.getItems(),savedCollection.getItems());

        System.out.println(collectionService.getAll());
        assertEquals(savedCollection,collectionService.getCollectionById(savedCollection.getId()));

    }
}

