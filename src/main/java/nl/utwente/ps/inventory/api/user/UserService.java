package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.repository.RoleRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, UserMapping userMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRespository;
        this.userMapper = userMapper;
    }

    public List<UserDTO> findAllUsers() {
        return userMapper.toDTO(userRepository.findAll());
    }

    public UserDTO findUserById(Integer id) {
        return userMapper.toDTO(userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id)));

    }

    public List<UserDTO> findUsersByRoleId(Integer roleId) {
        Role role = roleRepository.findById(roleId).
                orElseThrow(() -> new RoleNotFoundException(roleId));

        return userMapper.toDTO(userRepository.findByRole(role));

    }

    public UserDTO findUserByCredentials(String email, String password) {
        return userMapper.toDTO(userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new UserNotFoundException("Invalid email address or password")));

    }
}
