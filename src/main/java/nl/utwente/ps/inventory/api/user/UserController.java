package nl.utwente.ps.inventory.api.user;

import jakarta.servlet.http.HttpServletRequest;
import nl.utwente.ps.inventory.api.borrow.BorrowItemService;
import nl.utwente.ps.inventory.api.email.EmailService;
import nl.utwente.ps.inventory.api.exception.UserNotFoundException;
import nl.utwente.ps.inventory.api.role.RoleDTO;
import nl.utwente.ps.inventory.middleware.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final BorrowItemService borrowItemService;

    public UserController(UserService userService, EmailService emailService, JwtService jwtService, BorrowItemService borrowItemService) {
        this.userService = userService;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.borrowItemService = borrowItemService;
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
    @PreAuthorize("hasAuthority('Admin')")
    UserDTO changeUserRole(@RequestBody RoleDTO roleBody, @PathVariable Integer id) {
        if (id == null || userService.getUserIdFromSession().equals(id)) {
            throw new UserNotFoundException("Invalid user selected");
        }

        UserDTO user = userService.updateUserRole(roleBody, id);

        try {
            emailService.sendRoleChanged(user);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return user;
    }

    @PostMapping("/forgotPassword")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void forgotPassword(@RequestBody UserLoginDTO userBody) {
        UserDTO user = userService.findUserByEmail(userBody.getEmail());
        String token = userService.generateForgotPasswordToken(userBody.getEmail());

        emailService.sendForgotPassword(user, token);
    }

    @PutMapping("/resetPassword")
    UserDTO resetPassword(@RequestParam String token, @RequestBody UserLoginDTO userBody) {
        String email = jwtService.getEmailFromJWT(token);
        if (!email.equals(userBody.getEmail())) {
            throw new UserNotFoundException("Invalid token for resetting your password");
        }
        UserDTO user = userService.updatePassword(email, userBody.getPassword());

        try {
            emailService.sendPasswordChanged(user);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return user;
    }

    @PutMapping("/update")
    UserDTO updateUser(@RequestBody UserLoginDTO userBody) {
        String email = userBody.getEmail();
        if (!userService.getUserIdFromSession().equals(userService.findUserByEmail(email).getId())) {
            throw new UserNotFoundException("Invalid email or expired token");
        }

        UserDTO user = userService.updatePassword(email, userBody.getPassword());

        try {
            emailService.sendPasswordChanged(user);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return user;
    }

    @PostMapping("/otp/request")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void requestOtp(@RequestBody UserLoginDTO userBody) {
        Integer otp = userService.getOneTimePassword(userBody.getEmail());

        UserDTO user = userService.findUserByEmail(userBody.getEmail());
        emailService.sendLoginCode(user, otp);
    }

    @PostMapping("/otp/login")
    ResponseEntity<UserService.LoginResponse> loginOtp(@RequestBody UserLoginDTO userBody) {
        return userService.checkOneTimePassword(userBody);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    UserDTO newUser(@RequestBody UserSignupDTO userBody) {
        UserDTO user = userService.createNewUser(userBody);

        try {
            emailService.sendWelcome(user);
        } catch (Exception e) {
            // it's possible that the email service does not work properly, but the user is still created
            // so it's better to just ignore this error for the frontend and only log it to the console
            logger.error(e.getMessage(), e);
        }

        return user;
    }

    @PostMapping("/login")
    ResponseEntity<UserService.LoginResponse> loginUser(@RequestBody UserLoginDTO userBody) {
        return userService.checkUserLogin(userBody);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logoutUser(HttpServletRequest request) {
        userService.clearUserContext(request);
    }

    @DeleteMapping("/")
    void deleteAccount() {
        userService.deleteUser(userService.getUserIdFromSession());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('Admin')")
    void deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
    }

    @GetMapping("/userWithBorrowedItems")
    @PreAuthorize("hasAuthority('Admin')")
    List<UserDTO> getAllUsersWithBorrowItems() {
        return borrowItemService.findUsersWithBorrowItems();
    }

    @GetMapping("/session")
    UserDTO getUserSession() {
        return userService.findUserById(userService.getUserIdFromSession());
    }
}


