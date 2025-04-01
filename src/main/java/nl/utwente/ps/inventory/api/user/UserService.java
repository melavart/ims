package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserAlreadyExistsException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.mappers.UserMapper;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final BorrowItemService borrowItemService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(BorrowItemService borrowItemService, UserRepository userRepository, UserMapper userMapper) {
        this.borrowItemService = borrowItemService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public List<UserDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    public UserDTO findUserById(Integer id) {
        return userMapper.toDTO(userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id)));
    }

    public List<UserDTO> findUsersWithBorrowItems() {
        // Fetch all users
        List<User> allUsers = userRepository.findAll();

        // Filter users who have borrowed items using BorrowItemService
        List<User> usersWithBorrowItems = allUsers.stream()
                .filter(user -> !borrowItemService.getAllBorrowItemsByUserId(user.getId()).isEmpty())
                .toList();

        // Map the filtered users to DTOs
        return userMapper.toDTOList(usersWithBorrowItems);
    }

    public List<UserDTO> findUsersByRoleId(Integer roleId) {
        Role role;
        try {
            role = Role.fromValue(roleId);
        } catch (IllegalArgumentException e) {
            throw new RoleNotFoundException(roleId);
        }

        return userMapper.toDTOList(userRepository.findByRole(role));

    }

    public UserDTO updateUserRole(Role role, Integer id) {

        return userRepository.findById(id)
                .map(user -> {
                    user.setRole(role);
                    return userMapper.toDTO(userRepository.save(user));
                })
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public UserDTO validateUserByCredentials(UserLoginDTO userLoginDTO) {
        //TODO implement securely
        String email = userLoginDTO.getEmail();
        String password = userLoginDTO.getPassword();
        return userMapper.toDTO(userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new UserNotFoundException("Invalid email address or password")));
    }

    public UserDTO createNewUser(UserSignupDTO userSignupDTO) {
        User user = userMapper.toEntity(userSignupDTO);

        // Check if there already exists a user with that email
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new UserAlreadyExistsException(user.getEmail());
        }
        return userMapper.toDTO(userRepository.save(user));
    }

}
