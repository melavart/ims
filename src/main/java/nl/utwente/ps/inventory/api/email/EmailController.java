package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;
    private final UserService userService;

    public EmailController(EmailService emailService, UserService userService) {
        this.emailService = emailService;
        this.userService = userService;
    }

    @PostMapping("/")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendEmail(@RequestBody EmailDTO email) {
        emailService.sendEmail(email);
    }


    @PostMapping("/welcome")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sendWelcome(@RequestParam(name = "user") Integer userId) {
        UserDTO user = userService.findUserById(userId);
        emailService.sendWelcomeMessage(user);
    }


}
