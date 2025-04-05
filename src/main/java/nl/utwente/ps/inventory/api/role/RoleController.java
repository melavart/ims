package nl.utwente.ps.inventory.api.role;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.database.Role;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/role")
public class RoleController {


    @GetMapping("/")
    List<RoleDTO> getAllRoles() {
        return Arrays.stream(Role.values()).map(RoleDTO::fromRole).toList();
    }

    @GetMapping("/{id}")
    RoleDTO getRole(@PathVariable Integer id) {
        Role role;
        try {
            role = Role.fromValue(id);
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException(id);
        }

        return RoleDTO.fromRole(role);
    }

}
