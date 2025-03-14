package nl.utwente.ps.inventory.api;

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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class RoleControllerTest {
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

        RoleDTO res2 = roleService.createRole(dto1);
        List<RoleDTO> list2 = roleService.findAllRoles();

        assertEquals(2, list2.size());
        assertEquals(res2, roleService.findRoleById(res2.getId()));
        assertIterableEquals(List.of(res1, res2), list2);
    }

    @Test
    void testRoleAPI() {

    }
}
