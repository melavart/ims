package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;
    private final UserService userService;

    public EmailController(EmailService emailService, UserService userService) {
        this.emailService = emailService;
        this.userService = userService;
    }

    @GetMapping("/")
    public List<EmailService.EmailTemplate> getEmailTemplates() {
        return emailService.getEmailTemplates();
    }

    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendEmail(@RequestBody EmailDTO email) {
        emailService.sendEmail(email);
    }


    @GetMapping("/{template}")
    public ResponseEntity<String> showPreview(@PathVariable String template, @RequestParam Integer userId, @RequestParam Map<String, Object> variables) {

        UserDTO user = userService.findUserById(userId);

        String content = emailService.getProcessedTemplate(user, template, variables);
        return ResponseEntity.of(Optional.of(content));
    }

    @PostMapping("/{template}")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendTemplateEmail(@PathVariable String template, @RequestBody TemplateEmailDTO email) {
        // set the correct template
        email.setTemplate(template);

        emailService.sendTemplateEmail(email);
    }


}
