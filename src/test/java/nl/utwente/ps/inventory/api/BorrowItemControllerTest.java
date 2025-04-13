package nl.utwente.ps.inventory.api;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserLoginDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.api.user.UserSignupDTO;
import nl.utwente.ps.inventory.database.BorrowItem;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.middleware.JwtService;
import nl.utwente.ps.inventory.utils.ApiUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Disabled("Disabled until the test is fixed, and uses ApiUtils for creating database entries")
@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class BorrowItemControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private static final String API = "/api/borrowedItems/";

    private String token;
    @Autowired
    private ApiUtils apiUtils;

    @BeforeEach
    void init() {
        UserDTO user = apiUtils.createUser(Role.ADMIN);
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        UserLoginDTO login = new UserLoginDTO(user.getEmail(), user.getFirstName());
        // Optional: Create a test user and retrieve a JWT token
        token = userService.checkUserLogin(login).getBody().token(); // Replace with a valid test email

    }

    @Test
    void testGetAllBorrowedItemsByUserId() throws Exception {
        mockMvc.perform(get(API)
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetBorrowedItemById() throws Exception {
        // TODO create an item using the service/apiUtils to make an existing item
        mockMvc.perform(get(API + "item")
                        .param("itemId", "1"))  // Use an actual ID that exists in your test DB
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(1));
    }

    @Test
    void testAddBorrowItems() throws Exception {
        // TODO why use constant values?? Those values do probably not exist.
        // To let the test work, create things using the ApiUtils, otherwise the service will fail since you provide invalid data
        List<BorrowItemDTO> borrowItems = List.of(
                new BorrowItemDTO(null, 4, 7, 22, null, null, 1,
                        1744109084L, 1744281884L, 1744281884L)
        );

        mockMvc.perform(post(API)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowItems)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteBorrowItem() throws Exception {
        mockMvc.perform(delete(API)
                        .param("borrowedItemId", "1")) // Replace with a valid ID
                .andExpect(status().isOk());
    }

    @Test
    void testGetAvailableItemsByCollectionId() throws Exception {
        mockMvc.perform(get(API + "availableitems")
                        .param("collectionId", "7"))
                .andExpect(status().isOk());
    }
}
