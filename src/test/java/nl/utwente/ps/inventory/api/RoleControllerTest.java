package nl.utwente.ps.inventory.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.api.role.RoleService;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.mappers.RoleMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RoleControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleMapper roleMapper;

    private static final String API = "/api/role/";

    @BeforeEach
    void init() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testUserDTO() {
        RoleDTO dto = new RoleDTO(null, "role", 10);
        Role entity = new Role(null, "role", 10);

        assertEquals(entity, roleMapper.toEntity(dto));
        assertEquals(dto, roleMapper.toDTO(entity));
    }

    @Test
    void testRoleService() {
        RoleDTO dto1 = new RoleDTO(null, "roleA", 1);
        RoleDTO dto2 = new RoleDTO(null, "roleB", 0);

        RoleDTO res1 = roleService.createRole(dto1);
        List<RoleDTO> list1 = roleService.findAllRoles();

        assertNotNull(res1.getId());
        assertEquals(1, list1.size());
        assertEquals(res1, list1.getFirst());

        RoleDTO res2 = roleService.createRole(dto2);
        List<RoleDTO> list2 = roleService.findAllRoles();

        assertEquals(2, list2.size());
        assertEquals(res2, roleService.findRoleById(res2.getId()));
        assertIterableEquals(List.of(res1, res2), list2);
    }

    @Test
    void testRoleAPI() throws Exception {
        List<RoleDTO> rolesBefore = getAllRolesFromAPI();

        // test getAllRoles /api/user/
        String roleName = UUID.randomUUID().toString();
        Integer permissionLevel = new Random().nextInt();
        RoleDTO roleDTO = new RoleDTO(null, roleName, permissionLevel);
        RoleDTO newRole = roleService.createRole(roleDTO);
        List<RoleDTO> rolesAfter = getAllRolesFromAPI();

        assertEquals(rolesBefore.size() + 1, rolesAfter.size());

        // test getRole /api/user/{id}
        Integer roleId = newRole.getId();
        mockMvc.perform(get(API + roleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(roleId))
                .andExpect(jsonPath("$.name").value(roleName))
                .andExpect(jsonPath("$.permissions").value(permissionLevel))
                .andReturn();

        List<RoleDTO> rolesEnd = getAllRolesFromAPI();
        assertEquals(rolesAfter.size(), rolesEnd.size());
    }

    private List<RoleDTO> getAllRolesFromAPI() throws Exception {
        // test if we get an array, can be empty
        MvcResult allRoles = mockMvc.perform(get(API))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        String jsonResult = allRoles.getResponse().getContentAsString();

        return objectMapper.readValue(jsonResult, new TypeReference<>() {});
    }
}
