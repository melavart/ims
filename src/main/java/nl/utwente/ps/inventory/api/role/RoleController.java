package nl.utwente.ps.inventory.api.role;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/")
    List<RoleDTO> getAllRoles() {
        return roleService.findAllRoles();
    }

    @GetMapping("/{id}")
    RoleDTO getRole(@PathVariable Integer id) {
        return roleService.findRoleById(id);
    }

}
