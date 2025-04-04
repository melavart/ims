package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.database.Role;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class RoleMapper {

    public Role toEntity(RoleDTO roleDTO) {
        for (Role role : Role.values()) {
            if (role.getId().equals(roleDTO.getId()) && role.getName().equals(roleDTO.getName())) {
                return role;
            }
        }
        throw new RoleNotFoundException("No role found with id '" + roleDTO.getId() + "' and name '" + roleDTO.getName());
    }
}
