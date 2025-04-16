package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.category.BaseCategoryDTO;
import nl.utwente.ps.inventory.api.collection.CollectionDTO;
import nl.utwente.ps.inventory.api.collection.CollectionService;
import nl.utwente.ps.inventory.api.typevar.TypeVarService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.mappers.BorrowItemMapper;
import nl.utwente.ps.inventory.repository.BorrowItemRepository;
import nl.utwente.ps.inventory.utils.ApiUtils;
import nl.utwente.ps.inventory.utils.UnixTime;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class BorrowItemControllerTest {

    private static final String API = "/api/borrowItems/";

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private CollectionService collectionService;

    @Autowired
    private TypeVarService typeVarService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserService.LoginResponse userSession;

    @Autowired
    private ApiUtils apiUtils;
    @Autowired
    private BorrowItemService borrowItemService;
    @Autowired
    private BorrowItemRepository borrowItemRepository;
    @Autowired
    private BorrowItemMapper borrowItemMapper;

    @BeforeEach
    void init() {
        apiUtils.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userSession = apiUtils.getLoggedInUser(Role.ADMIN);
    }

    @Test
    @Transactional
    void testBorrowItemService() throws Exception {
        // Create a user session

        // Initialize item collection
        ApiUtils.InitializedItemCollection objects = apiUtils.initializeItemCollection();

        // Create a BorrowItemDTO
        BorrowItemDTO borrowItemDTO = apiUtils.createBorrowItem(userSession.user(), objects.itemCollection(), UnixTime.getCurrentTime() + UnixTime.DAY);

        // Retrieve the saved borrow item (now with database-generated ID)
        List<BorrowItemDTO> createdBorrowItems = borrowItemService.getBorrowedItemsByUser(userSession.user().getId());
        BorrowItemDTO createdBorrowItem = createdBorrowItems.getFirst();

        // Verify borrow item creation
        assertNotNull(createdBorrowItem.getId());
        assertEquals(borrowItemDTO.getItemCollectionId(), createdBorrowItem.getItemCollectionId());
        assertEquals(borrowItemDTO.getBorrowedUntil(), createdBorrowItem.getBorrowedUntil());

        // Retrieve and verify the borrow item by ID
        BorrowItemDTO retrievedBorrowItem = borrowItemService.getBorrowItemById(createdBorrowItem.getId());
        assertEquals(createdBorrowItem, retrievedBorrowItem);

        // Update borrowedUntil date explicitly
        long newBorrowedUntilDate = UnixTime.getCurrentTime() + 2 * UnixTime.DAY;
        createdBorrowItem.setBorrowedUntil(newBorrowedUntilDate);

        assertNotNull(createdBorrowItem.getId(), "BorrowItem ID should not be null");

        // Perform update operation
        List<BorrowItemDTO> updatedBorrowItems = borrowItemService.updateBorrowedUntilDates(
                List.of(createdBorrowItem), userSession.user().getId());

        // Verify the updated item returned from the database has the new date
        assertEquals(newBorrowedUntilDate, updatedBorrowItems.getFirst().getBorrowedUntil());

        // Delete the borrow item
        borrowItemService.deleteBorrowItem(createdBorrowItem.getId());

        // Verify the borrow item no longer exists
        assertThrows(Exception.class, () -> borrowItemService.getBorrowItemById(createdBorrowItem.getId()));
    }


    @Test
    @Transactional
    void testGetBorrowedItems() throws Exception {
        ApiUtils.InitializedItemCollection objects = apiUtils.initializeItemCollection();
        BorrowItemDTO borrowItemDTO = apiUtils.createBorrowItemFromCollection(userSession.user(), objects.itemCollection(), UnixTime.getCurrentTime() + UnixTime.DAY);

        List<BorrowItemDTO> borrowedItems = borrowItemService.getBorrowedItemsByUser(userSession.user().getId());
        assertFalse(borrowedItems.isEmpty());
        assertEquals(1, borrowedItems.size());
        assertEquals(borrowItemDTO.getItemCollectionId(), borrowedItems.get(0).getItemCollectionId());
    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + userSession.token());
        return headers;
    }

    /**
     * Helper function to get all the borrow items from the API
     */
    List<BorrowItemDTO> getAllBorrowItemsFromAPI() throws Exception {
        // test if we get an array, can be empty
        MvcResult getAll = mockMvc.perform(get(API).headers(getHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        String jsonResult = getAll.getResponse().getContentAsString();

        return objectMapper.readValue(jsonResult, new TypeReference<>() {
        });
    }

    @Test
    void testBorrowItemAPI() throws Exception {
        ApiUtils.InitializedItemCollection objects = apiUtils.initializeItemCollection();
        // Step 1: Get the list of borrow items before adding a new one
        List<BorrowItemDTO> borrowItemsBefore = getAllBorrowItemsFromAPI();

        // Step 2: Create a new borrow item
        String itemName = UUID.randomUUID().toString();
        BorrowItemDTO borrowItemDTO = new BorrowItemDTO(null, userSession.user().getId(), objects.itemCollection().getId(), null, objects.itemCollection().getName(), null, 1, UnixTime.getCurrentTime(), UnixTime.getCurrentTime() + UnixTime.DAY, UnixTime.getCurrentTime() + UnixTime.DAY);

        String requestBody = objectMapper.writeValueAsString(List.of(borrowItemDTO)); // Wrap in a list for the API
        MvcResult response = mockMvc.perform(post(API).headers(getHeaders())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk()) // The controller returns 200 OK for successful creation
                .andReturn();

        // Step 3: Parse the response to get the created borrow item
        String jsonResult = response.getResponse().getContentAsString();
        List<BorrowItemDTO> createdBorrowItems = objectMapper.readValue(jsonResult, new TypeReference<>() {});
        assertFalse(createdBorrowItems.isEmpty(), "The created borrow items list should not be empty");
        BorrowItemDTO createdBorrowItem = createdBorrowItems.get(0);
        assertNotNull(createdBorrowItem.getId(), "The created borrow item should have an ID");

        // Step 4: Get the list of borrow items after adding the new one
        List<BorrowItemDTO> borrowItemsAfterAdd = getAllBorrowItemsFromAPI();
        assertEquals(borrowItemsBefore.size() + 1, borrowItemsAfterAdd.size(), "The size of borrow items should increase by 1");

        // Step 5: Validate the created borrow item
        mockMvc.perform(get(API + "/")
                        .headers(getHeaders()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.id==" + createdBorrowItem.getId() + ")]").exists());

        // Step 6: Delete the created borrow item
        mockMvc.perform(delete(API + "/" + createdBorrowItem.getId())
                        .headers(getHeaders()))
                .andExpect(status().isOk())
                .andReturn();

        // Step 7: Get the list of borrow items after deletion
        List<BorrowItemDTO> borrowItemsAfterRemove = getAllBorrowItemsFromAPI();
        assertEquals(borrowItemsBefore.size(), borrowItemsAfterRemove.size(), "The size of borrow items should return to the original size");
    }
}