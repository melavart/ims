package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.category.CategoryDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.mappers.CategoryMapper;
import nl.utwente.ps.inventory.api.category.CategoryService;
import nl.utwente.ps.inventory.database.Category;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;  // For GET requests
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;  // To check the HTTP status
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;  // To check JSON responses


@SpringBootTest
@ActiveProfiles("test")
class CategoryControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;  // For converting objects to JSON

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryMapper categoryMapper;

    private static final String API = "/api/category/";

    private  UserService.LoginResponse userSession;
    @Autowired
    private ApiUtils apiUtils;


    @BeforeEach
    void init() {
        apiUtils.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userSession = apiUtils.getLoggedInUser(Role.ADMIN);
    }

    @Test
    void testCategoryDTO() {
        BaseCategoryDTO dto = new BaseCategoryDTO(null, "test");
        Category entity = new Category(null, "test");

        assertEquals(entity, categoryMapper.toEntity(dto));
        assertEquals(dto, categoryMapper.toBaseCategoryDTO(entity));
    }

    @Test
    void testCategoryService() {
        // it is possible that the database is NOT empty, so get everything that's in there
        List<BaseCategoryDTO> categories = categoryService.getAllCategories();

        BaseCategoryDTO dto = new BaseCategoryDTO(null, "test");
        CategoryDTO res = categoryService.createCategory(dto);

        assertNotNull(res.getId());
        assertNotNull(res.getVariables());

        assertEquals(res, categoryService.getCategoryById(res.getId()));

        List<BaseCategoryDTO> newCategories = new ArrayList<>(categories);
        newCategories.add(res);

        assertIterableEquals(newCategories, categoryService.getAllCategories());

        BaseCategoryDTO updatedDto = new BaseCategoryDTO(res.getId(), "updated test");
        BaseCategoryDTO updatedRes = categoryService.updateCategory(updatedDto);
        assertEquals(updatedDto, updatedRes);

        categoryService.deleteCategory(res.getId());
        assertIterableEquals(categories, categoryService.getAllCategories());
    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + userSession.token());
        return headers;
    }


    /**
     * Helper function to get all the categories from the API
     */
    List<CategoryDTO> getAllCategoriesFromAPI() throws Exception {
        // test if we get an array, can be empty
        MvcResult getAll = mockMvc.perform(get(API).headers(getHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        String jsonResult = getAll.getResponse().getContentAsString();

        return objectMapper.readValue(jsonResult, new TypeReference<>() {});
    }

    @Test
    void testCategoryAPI() throws Exception {

        String jsonResult;
        List<CategoryDTO> categoriesBefore = getAllCategoriesFromAPI();

        // insert a new category
        String categoryName = UUID.randomUUID().toString();
        BaseCategoryDTO categoryDTO = new BaseCategoryDTO(null, categoryName);
        String requestBody = objectMapper.writeValueAsString(categoryDTO);
        MvcResult response = mockMvc.perform(post(API).headers(getHeaders())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(categoryName))
                .andExpect(jsonPath("$.variables").isArray())
                .andReturn();
        jsonResult = response.getResponse().getContentAsString();
        Integer categoryId = JsonPath.read(jsonResult, "$.id");

        List<CategoryDTO> categoriesAfterAdd = getAllCategoriesFromAPI();

        // before should be 1 less than the current size of categories
        // WARNING: Since this makes use of the database, it is possible (in a rare scenario) that this fails
        assertEquals(categoriesBefore.size() + 1, categoriesAfterAdd.size());

        // Validate the category information
        mockMvc.perform(get(API + categoryId).headers(getHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId))
                .andExpect(jsonPath("$.name").value(categoryName))
                .andExpect(jsonPath("$.variables").isArray())
                .andReturn();

        // remove the category
        mockMvc.perform(delete(API + categoryId).headers(getHeaders()))
                .andExpect(status().isOk())
                .andReturn();

        List<CategoryDTO> categoriesAfterRemove = getAllCategoriesFromAPI();

        assertEquals(categoriesBefore.size(), categoriesAfterRemove.size());
    }

}
