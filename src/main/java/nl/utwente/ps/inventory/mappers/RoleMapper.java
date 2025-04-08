package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.database.Role;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class RoleMapper {

    public Role toEntity(RoleDTO roleDTO) {
        try {
            return Role.fromValue(roleDTO.getId());
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException("No role found with id '" + roleDTO.getId() + "'");
        }
    }

    public RoleDTO toDTO(Role role) {
        try {
            return new RoleDTO(role.getId(), role.getName());
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException("No role found with id '" + role.getId() + "'");
        }
    }
}
