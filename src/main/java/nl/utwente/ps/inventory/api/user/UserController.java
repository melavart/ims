package nl.utwente.ps.inventory.api.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/")
    List<UserDTO> getAllUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/{id}")
    UserDTO getUser(@PathVariable Integer id) {
        return userService.findUserById(id);
    }

    @GetMapping("/role/{roleId}")
    List<UserDTO> getUsersByRole(@PathVariable Integer roleId) {
        return userService.findUsersByRoleId(roleId);
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponse> validateCredentials(@RequestBody UserLoginDTO userBody) {
        //TODO implement securely
        String email = userBody.getEmail();
        String password = userBody.getPassword();

        UserDTO user = userService.findUserByCredentials(email, password);

        UUID uuid = UUID.randomUUID();
        long expireTime = System.currentTimeMillis() + 1000 * 3600;

        LoginResponse loginResponse = new LoginResponse(user, uuid.toString(), expireTime);
        return ResponseEntity.ok(loginResponse);
    }

    private record LoginResponse(UserDTO user, String token, long expireTime) { }

}


