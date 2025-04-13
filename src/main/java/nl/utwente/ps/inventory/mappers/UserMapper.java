package nl.utwente.ps.inventory.mappers;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserLoginDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import nl.utwente.ps.inventory.api.user.UserSignupDTO;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class UserMapper {

    public abstract UserDTO toDTO(User user);

    public abstract UserLoginDTO toLoginDTO(User user);

    public User toEntity(UserSignupDTO userSignupDTO) {
        User.UserBuilder user = User.builder()
                .firstName(userSignupDTO.getFirstName())
                .lastName(userSignupDTO.getLastName())
                .email(userSignupDTO.getEmail())
                .password(userSignupDTO.getPassword()) // make sure it is hashed already
                .universityId(userSignupDTO.getUniversityId());

        // Get role object based on permission the guest level permissions, level 0
        user.role(Role.GUEST);

        return user.build();
    }

    public abstract User toEntity(UserDTO userDTO);

    public abstract List<UserDTO> toDTOList(List<User> users);
}
