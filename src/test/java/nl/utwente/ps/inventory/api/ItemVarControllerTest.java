//package nl.utwente.ps.inventory.api;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
//import nl.utwente.ps.inventory.api.category.CategoryDTO;
//import nl.utwente.ps.inventory.api.category.CategoryService;
//import nl.utwente.ps.inventory.api.category.VariableDTO;
//import nl.utwente.ps.inventory.api.collection.BaseCollectionDTO;
//import nl.utwente.ps.inventory.api.collection.CollectionDTO;
//import nl.utwente.ps.inventory.api.itemvar.ItemVarDTO;
//import nl.utwente.ps.inventory.api.itemvar.ItemVarService;
//import nl.utwente.ps.inventory.api.typevar.TypeVarDTO;
//import nl.utwente.ps.inventory.api.typevar.TypeVarService;
//import nl.utwente.ps.inventory.database.TypeVar;
//import nl.utwente.ps.inventory.utils.ApiUtils;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//import org.springframework.web.context.WebApplicationContext;
//
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//@ActiveProfiles("test")
//class ItemVarControllerTest {
//
//    @Autowired
//    private WebApplicationContext webApplicationContext;
//
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;  // For converting objects to JSON
//
//    @Autowired
//    private ItemVarService itemVarService;
//
//    @Autowired
//    private ApiUtils apiUtils;
//
//    private ApiUtils.InitializedItemCollection item;
//    @Autowired
//    private CategoryService categoryService;
//    @Autowired
//    private TypeVarService typeVarService;
//
//    @BeforeEach
//    void init() {
//        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
//        item = apiUtils.initializeItemCollection();
//    }
//
//
//    @Test
//    void testService() {
//
//        List<ItemVarDTO> itemVars = new ArrayList<>();
//        for(int i = 0; i < item.variables().size(); i++) {
//            // variable[i] is the variable of value[i], since they are added "simultaneously" to the lists
//            VariableDTO variable = item.variables().get(i);
//            TypeVarDTO<?> typeVar = item.values().get(i);
//
//            ItemVarDTO itemVar = new ItemVarDTO(variable.getName(), Set.of(typeVar.getValue()));
//
//            assertEquals(itemVar, itemVarService.getByVariableName(variable.getName()));
//            assertEquals(itemVar, itemVarService.getByVariableNameAndCategory(variable.getName(), item.category()));
//
//            itemVars.add(itemVar);
//        }
//
//        List<ItemVarDTO> actualItemVars = itemVarService.getAllByCategory(item.category());
//        assertEquals(itemVars.size(), actualItemVars.size());
//        assertTrue(actualItemVars.containsAll(itemVars));
//
//    }
//
//    @Test
//    void testServiceWithMultipleItems() {
//        // initialize the new collection with its type vars
//        BaseCollectionDTO newCollection = apiUtils.createItemCollectionDTO(item.category());
//        List<TypeVarDTO<?>> newValues = apiUtils.initializeTypeVars(newCollection, item.variables());
//
//        for (int i = 0; i < item.variables().size(); i++) {
//            VariableDTO variable = item.variables().get(i);
//            TypeVarDTO<?> t1 = item.values().get(i);
//            TypeVarDTO<?> t2 = newValues.get(i);
//
//            assertNotEquals(t1, t2);
//
//            // values can be duplicates, so we cannot use Set.of()
//            Set<Object> values = new HashSet<>();
//            values.add(t1.getValue());
//            values.add(t2.getValue());
//
//            // validate get by name
//            ItemVarDTO itemVar = new ItemVarDTO(variable.getName(), values);
//            assertEquals(itemVar, itemVarService.getByVariableName(variable.getName()));
//
//            // validate get by name and category, should result in the same set
//            itemVar = new ItemVarDTO(variable.getName(), values);
//            assertEquals(itemVar, itemVarService.getByVariableName(variable.getName()));
//        }
//    }
//
//    @Test
//    void testServiceWithMultipleCategories() {
//        BaseCategoryDTO newCategory = apiUtils.createCategory();
//        BaseCollectionDTO newCollection = apiUtils.createItemCollectionDTO(newCategory);
//
//        for (int i = 0; i < item.variables().size(); i++) {
//            // get the existing variable and create a new variable
//            VariableDTO v1 = item.variables().get(i);
//            VariableDTO v2 = categoryService.addVariable(newCategory, v1);
//
//            // objects should not be equal, but names should
//            assertNotEquals(v1, v2);
//            assertEquals(v1.getName(), v2.getName());
//
//            // get the existing typevar and create a new typevar
//            TypeVarDTO<?> t1 = item.values().get(i);
//            TypeVarDTO<?> t2 = apiUtils.createTypeVar(newCollection, v2);
//
//            // objects should not be equal
//            assertNotEquals(t1, t2);
//
//
//            // values can be duplicates, so we cannot use Set.of()
//            Set<Object> values = new HashSet<>();
//            values.add(t1.getValue());
//            values.add(t2.getValue());
//
//            // getByVariableName should give the values of t1 and t2
//            ItemVarDTO itemVar = new ItemVarDTO(v1.getName(), values);
//            assertEquals(itemVar, itemVarService.getByVariableName(v1.getName()));
//
//            // getByVariableAndCategory should only list t1 for item.category()
//            itemVar = new ItemVarDTO(v1.getName(), Set.of(t1.getValue()));
//            assertEquals(itemVar, itemVarService.getByVariableNameAndCategory(v1.getName(), item.category()));
//
//            // getByVariableAndCategory should only list t2 for newCategory
//            itemVar = new ItemVarDTO(v2.getName(), Set.of(t2.getValue()));
//            assertEquals(itemVar, itemVarService.getByVariableNameAndCategory(v2.getName(), newCategory));
//
//        }
//
//
//
//    }
//
//
//}
