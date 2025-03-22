package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.middleware.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    private final JwtService jwtService;

    private final EmailService emailService;

    public UserController(UserService userService, JwtService jwtService, EmailService emailService) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.emailService = emailService;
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
        UserDTO user = userService.createNewUser(userBody);

        emailService.sendWelcomeMessage(user);

        return user;
    }

    @PostMapping("/login")
    ResponseEntity<LoginResponse> validateCredentials(@RequestBody UserLoginDTO userBody) {
        UserDTO user = userService.validateUserByCredentials(userBody);
        String token = jwtService.generateToken(user.getId());

        LoginResponse loginResponse = new LoginResponse(user, token);
        return ResponseEntity.ok(loginResponse);
    }

    private record LoginResponse(UserDTO user, String token) { }

}


