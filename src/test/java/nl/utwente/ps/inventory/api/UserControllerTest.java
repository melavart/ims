package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.exception.UserAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.api.role.RoleService;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserLoginDTO;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.io.UnsupportedEncodingException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
        if (roleService.findAllRoles().isEmpty()) {
        roleService.createRole(new RoleDTO(null, "admin", 2));
        roleService.createRole(new RoleDTO(null, "employee", 1));
        roleService.createRole(new RoleDTO(null, "guest", 0));
        }
    }

    @Test
    void testUserDTO() {
        UserSignupDTO signupDTO = new UserSignupDTO("a.b@student.utwente.nl",
                "s1234567", "a", "b", "password");
        User entity = new User(null, null, "a", "b",
                "a.b@student.utwente.nl", "password", "s1234567");
        UserDTO dto = new UserDTO(null, null, "a", "b",
                "a.b@student.utwente.nl", "s1234567");

        User mapped = userMapper.toEntity(signupDTO);
        assertNotEquals(entity, mapped);
        // through mapping the role gets set to the role with permission level 0
        mapped.setRole(null);
        assertEquals(entity, mapped);
        assertEquals(dto, userMapper.toDTO(entity));
    }

    @Test
    @Transactional
    void testUserService() {
        //test createNewUser
        UserSignupDTO signupDTO = new UserSignupDTO("e.mployee@utwente.nl",
                "m9876543", "eee", "mployee", "passwordM");
        UserDTO newUser = userService.createNewUser(signupDTO);
        List<UserDTO> list1 = userService.findAllUsers();

        assertNotNull(newUser.getId());
        assertNotNull(newUser.getRole());
        assertEquals(0, newUser.getRole().getPermissions());
        assertEquals("e.mployee@utwente.nl", newUser.getEmail());
        assertEquals("m9876543", newUser.getUniversityId());
        assertEquals(1, list1.size());
        assertEquals(newUser, list1.getFirst());

        // test findAllUsers
        UserDTO guest = userService.createNewUser(new UserSignupDTO("s.tudent@student.utwente.nl",
                "s1234567", "sss", "tudent", "passwordS"));
        List<UserDTO> list2 = userService.findAllUsers();
        assertEquals(2, list2.size());
        //test findUserById
        assertEquals(guest, userService.findUserById(guest.getId()));
        assertEquals(List.of(newUser, guest), list2);

        //test findUsersByRoleId
        List<UserDTO> list3 = userService.findUsersByRoleId(newUser.getRole().getId());
        assertIterableEquals(list2, list3);

        // test updateUserRole
        UserDTO employee = userService.updateUserRole(roleService.findRoleByPermissionLevel(1), newUser.getId());
        assertNotEquals(newUser.getRole(), employee.getRole());
        assertEquals(1, userService.findUsersByRoleId(guest.getRole().getId()).size());
        assertEquals(1, userService.findUsersByRoleId(employee.getRole().getId()).size());

        // test validateUserByCredentials
        UserLoginDTO loginEmployee = new UserLoginDTO("e.mployee@utwente.nl", "passwordM");
        UserDTO loggedInEmployee = userService.validateUserByCredentials(loginEmployee);
        assertEquals(employee, loggedInEmployee);

        // test login exception
        UserLoginDTO nonExistingUser = new UserLoginDTO("s.tudent@utwente.nl", "wrongPassword");
        UserNotFoundException notFoundException = assertThrows(UserNotFoundException.class, () -> {
            userService.validateUserByCredentials(nonExistingUser);
        });
        assertEquals("Invalid email address or password", notFoundException.getMessage());

        // test signup exception
        UserSignupDTO existingUser = new UserSignupDTO("s.tudent@student.utwente.nl", "someId",
                "firstName", "lastName", "somePassword");
        UserAlreadyExistsException alreadyExistingException = assertThrows(UserAlreadyExistsException.class, () -> {
            userService.createNewUser(existingUser);
        });
        assertTrue(alreadyExistingException.getMessage().contains(existingUser.getEmail()));

        // test findById exception
        Integer nonExistingId = 25;
        UserNotFoundException idNotFoundException = assertThrows(UserNotFoundException.class, () -> {
            userService.findUserById(25);
        });
        assertTrue(idNotFoundException.getMessage().contains(nonExistingId.toString()));
    }

    @Test
    void testUserAPI() throws Exception {
        List<UserDTO> usersBefore = getAllUsersFromAPI();

        // test getALLUsers /api/user/


        // test getUser /api/user/{id}


        // test getUsersByRole /api/user/role/{roleId}


        // test changeUserRole /api/user/{id}/role


        // test newUser /api/user/signup


        // test validateCredentials /api/user/login
    }

    private List<UserDTO> getAllUsersFromAPI() throws Exception {
        // test if we get an array, can be empty
        MvcResult allUsers = mockMvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        String jsonResult = allUsers.getResponse().getContentAsString();

        return objectMapper.readValue(jsonResult, new TypeReference<>() {});
    }
}
