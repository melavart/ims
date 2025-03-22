package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.RoleMapper;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.RoleRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, UserMapper userMapper, RoleMapper roleMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    public UserDTO findUserById(Integer id) {
        return userMapper.toDTO(userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id)));
    }

    public List<UserDTO> findUsersByRoleId(Integer roleId) {
        Role role = roleRepository.findById(roleId).
                orElseThrow(() -> new RoleNotFoundException(roleId));

        return userMapper.toDTOList(userRepository.findByRole(role));

    }

    public UserDTO updateUserRole(RoleDTO roleDTO, Integer id) {

        return userRepository.findById(id)
                .map(user -> {
                    user.setRole(roleMapper.toEntity(roleDTO));
                    return userMapper.toDTO(userRepository.save(user));
                })
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public UserDTO validateUserByCredentials(UserLoginDTO userLoginDTO) {
        User user = userRepository.findByEmail(userLoginDTO.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Invalid email address"));
        if (!validatePassword(userLoginDTO.getPassword(), user.getPassword())) {
            throw new UserNotFoundException("Invalid password");
        }
        return userMapper.toDTO(user);

    }

    public UserDTO createNewUser(UserSignupDTO userSignupDTO) {
        // Check if there already exists a user with that email
        if (userRepository.existsByEmail(userSignupDTO.getEmail())) {
            throw new UserAlreadyExistsException(userSignupDTO.getEmail());
        }
        userSignupDTO.setPassword(hashPassword(userSignupDTO.getPassword()));
        return userMapper.toDTO(userRepository.save(userMapper.toEntity(userSignupDTO)));
    }

    private String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    private boolean validatePassword(String givenPassword, String correctPassword) {
        return passwordEncoder.matches(givenPassword, correctPassword);
    }

}
