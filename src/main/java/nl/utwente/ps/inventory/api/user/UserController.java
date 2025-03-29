package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.middleware.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;

    public UserController(UserService userService, EmailService emailService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.emailService = emailService;
        this.authenticationManager = authenticationManager;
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
        UserDTO user = userService.findUserByEmail(userBody.getEmail());
        String token = userService.validateUserByCredentials(userBody);
        return ResponseEntity.ok(new LoginResponse(user, token));
    }

    private record LoginResponse(UserDTO user, String token) { }

}


