package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.role.RoleDTO;
import org.springframework.http.HttpStatus;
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

    @PutMapping("/{id}/role")
    UserDTO changeUserRole(@RequestBody RoleDTO roleDTO, @PathVariable Integer id) {
        //TODO header info to validate permissions?

        return userService.updateUserRole(roleDTO, id);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    UserDTO newUser(@RequestBody UserSignupDTO userBody) {
        return userService.createNewUser(userBody);
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponse> validateCredentials(@RequestBody UserLoginDTO userBody) {
        //TODO implement securely
        UserDTO user = userService.validateUserByCredentials(userBody);

        UUID uuid = UUID.randomUUID();
        long expireTime = System.currentTimeMillis() + 1000 * 3600;

        LoginResponse loginResponse = new LoginResponse(user, uuid.toString(), expireTime);
        return ResponseEntity.ok(loginResponse);
    }

    private record LoginResponse(UserDTO user, String token, long expireTime) { }

}


