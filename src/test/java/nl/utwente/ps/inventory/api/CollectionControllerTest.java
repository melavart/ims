package nl.utwente.ps.inventory.api;


import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryMapper;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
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

    @Autowired
    private TypeVarService typeVarService;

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
        Set<TypeVar<?>> typeVars = new HashSet<>();
        Set<Item> items = new HashSet<>();
        return new ItemCollection(null, "Battery", category, ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "", typeVars, items);
    }

    public CollectionDTO initNewCollectionDTO() {
        Category category = new Category(null, "Batteries");
        return new CollectionDTO(null, "Battery",category, ItemCollectionType.BULK, 40, 10, "a collection of batteries", "Strukton", "Zilverling 1024", "", null, null);
    }

    @Test
    public void testCollectionDTO() {
        ItemCollection collection = initNewCollection();
        CollectionDTO dto = initNewCollectionDTO();
        dto.setItems(new HashSet<>());
        dto.setVariables(new HashSet<>());
        assertEquals(collection, collectionMapper.collectionToCollectionEntity(dto));
        assertEquals(dto, collectionMapper.collectionToCollectionDTO(collection));
    }

    @Test
    public void testCollectionSaving() {
        CollectionDTO dto = initNewCollectionDTO();

        BaseCategoryDTO categoryDTO = categoryMapper.categoryToBaseCategoryDTO(dto.getCategory());
        CategoryDTO cat = categoryService.createCategory(categoryDTO);
        dto.setCategory(categoryMapper.categoryDTOtoCategory(cat));

        dto.setItems(new HashSet<>());
        dto.setVariables(new HashSet<>());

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
        assertEquals(dto.getVariables(), savedCollection.getVariables());
        assertEquals(dto.getItems(),savedCollection.getItems());

        assertEquals(savedCollection,collectionService.getCollectionById(savedCollection.getId()));

    }

    @Test
    public void testCollectionVariableUpdate() {
        Random rand = new Random();
        CollectionDTO dto = initNewCollectionDTO();
        Integer variableId = 10;

        BaseCategoryDTO categoryDTO = categoryMapper.categoryToBaseCategoryDTO(dto.getCategory());
        CategoryDTO cat = categoryService.createCategory(categoryDTO);
        dto.setCategory(categoryMapper.categoryDTOtoCategory(cat));

        dto.setItems(new HashSet<>());
        dto.setVariables(new HashSet<>());

        CollectionDTO savedCollection = collectionService.createCollection(dto);

        TypeVarIdDTO idDTO = new TypeVarIdDTO(savedCollection.getId(), variableId);
        TypeVarId idEntity = new TypeVarId(savedCollection.getId(), variableId);

        Variable variable = new Variable();
        variable.setId(variableId);
        BoolVarDTO varDTO = new BoolVarDTO(idDTO, rand.nextBoolean());
        BoolVar entity = new BoolVar(idEntity,collectionMapper.collectionToCollectionEntity(savedCollection), variable, (Boolean) varDTO.getValue());
        Set<TypeVarDTO<?>> typeVarDTOs = new HashSet<>();
        typeVarDTOs.add(varDTO);

        CollectionDTO collectionWithVars = collectionService.addVariableToCollection(savedCollection.getId(),varDTO);
        assertEquals(collectionWithVars.getId(),savedCollection.getId());
        assertEquals(collectionWithVars.getName(),savedCollection.getName());
        assertEquals(collectionWithVars.getType(),savedCollection.getType());
        assertEquals(collectionWithVars.getCategory(),savedCollection.getCategory());
        assertEquals(collectionWithVars.getTotalQuantity(),savedCollection.getTotalQuantity());
        assertEquals(collectionWithVars.getAvailableQuantity(),savedCollection.getAvailableQuantity());
        assertEquals(collectionWithVars.getDescription(),savedCollection.getDescription());
        assertEquals(collectionWithVars.getVendor(),savedCollection.getVendor());
        assertEquals(collectionWithVars.getRoom(),savedCollection.getRoom());
        assertEquals(collectionWithVars.getPosition(),savedCollection.getPosition());
        assertEquals(collectionWithVars.getItems(),savedCollection.getItems());

        assertEquals(collectionWithVars,collectionService.getCollectionById(collectionWithVars.getId()));
        assertEquals(collectionWithVars.getVariables(),typeVarDTOs);



    }
}

