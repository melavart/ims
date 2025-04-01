package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.database.Role;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    private final EmailService emailService;

    public UserController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }


    @GetMapping("/")
    List<UserDTO> getAllUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/userWithBorrowedItems")
    List<UserDTO> getAllUsersWithBorrowItems() {
        return userService.findUsersWithBorrowItems();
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
    UserDTO changeUserRole(@RequestBody Role role, @PathVariable Integer id) {
        //TODO header info to validate permissions?

        return userService.updateUserRole(role, id);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    UserDTO newUser(@RequestBody UserSignupDTO userBody) {
        UserDTO user = userService.createNewUser(userBody);

        emailService.sendWelcomeMessage(user);

        return user;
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

    private record LoginResponse(UserDTO user, String token, long expireTime) {
    }

}


