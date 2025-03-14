package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.api.role.RoleService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.api.user.UserSignupDTO;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UserControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;
    @Autowired
    private RoleService roleService;

    @Autowired
    private UserMapper userMapper;

    private static final String API = "/api/user/";

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // Create the roles, so we can create users with a role
        roleService.createRole(new RoleDTO(null, "admin", 2));
        roleService.createRole(new RoleDTO(null, "employee", 1));
        roleService.createRole(new RoleDTO(null, "guest", 0));
    }

    @Test
    void testUserDTO() {
        UserSignupDTO signupDTO = new UserSignupDTO("a.b@student.utwente.nl", "s1234567", "a", "b", "password");
        User entity = new User(null, null, "a", "b",
                "a.b@student.utwente.nl", "password", "s1234567");
        UserDTO dto = new UserDTO(null, "a.b@student.utwente.nl", "s1234567");

        // through mapping the role gets set to the role with permission level 0
        User mapped = userMapper.toEntity(signupDTO);
        assertNotEquals(entity, mapped);
        mapped.setRole(null);
        assertEquals(entity, mapped);
        assertEquals(dto, userMapper.toDTO(entity));
    }

}
