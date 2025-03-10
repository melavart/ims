package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.exception.RoleNotFoundException;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.RoleRepository;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    UserController(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @GetMapping("/")
    List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    User getUser(@PathVariable Integer id) {
        return userRepository.findById(id).
                orElseThrow(() -> new UserNotFoundException(id));
    }

    @GetMapping("/role/{roleId}")
    List<User> getUsersByRole(@PathVariable Integer roleId) {
        Role role = roleRepository.findById(roleId).
                orElseThrow(() -> new RoleNotFoundException(roleId));

        return userRepository.findByRole(role);
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponse> validateCredentials(@RequestBody UserDTO userBody) {
        //TODO implement securely
        String email = userBody.getEmail();
        String password = userBody.getPassword();

        User user = userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new UserNotFoundException("Invalid email address or password"));

        UUID uuid = UUID.randomUUID();
        long expireTime = System.currentTimeMillis() + 1000 * 3600;

        LoginResponse loginResponse = new LoginResponse(user, uuid.toString(), expireTime);
        return ResponseEntity.ok(loginResponse);
    }

    private record LoginResponse(User user, String token, long expireTime) { }

}


