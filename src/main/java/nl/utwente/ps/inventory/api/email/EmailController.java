package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAuthority('Admin')")
    public void sendEmail(@RequestBody EmailDTO email) {
        emailService.sendEmail(email);
    }

}
