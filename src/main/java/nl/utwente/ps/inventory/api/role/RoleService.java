package nl.utwente.ps.inventory.api.role;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.mappers.RoleMapper;
import nl.utwente.ps.inventory.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    public RoleService(RoleRepository roleRepository, RoleMapper roleMapper) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    public List<RoleDTO> findAllRoles() {
        return roleMapper.toDTOList(roleRepository.findAll());
    }

    public RoleDTO findRoleById(Integer id) {
        return roleMapper.toDTO(roleRepository.findById(id)
                .orElseThrow(() -> new RoleNotFoundException(id)));
    }

    public RoleDTO findRoleByPermissionLevel(Integer permissionLevel) {
        return roleMapper.toDTO(roleRepository.findByPermissions(permissionLevel).
                orElseThrow(() -> new RoleNotFoundException(permissionLevel)));
    }

    public RoleDTO createRole(RoleDTO roleDTO) {
        return roleMapper.toDTO(roleRepository.save(roleMapper.toEntity(roleDTO)));
    }
}
