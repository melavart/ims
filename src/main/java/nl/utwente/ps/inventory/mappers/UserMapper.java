package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserLoginDTO;
import nl.utwente.ps.inventory.database.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserDTO toDTO(User user);

    User toEntity(UserLoginDTO userLoginDTO);

    List<UserDTO> toDTOList(List<User> users);
}
