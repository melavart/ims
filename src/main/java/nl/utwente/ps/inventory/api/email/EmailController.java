package nl.utwente.ps.inventory.api.email;

import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }


    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendEmail(@RequestBody EmailDTO email) {
        emailService.sendEmail(email);
    }


    @GetMapping("/{template}")
    public ResponseEntity<String> showPreview(@PathVariable String template, @RequestParam Map<String,Object> variables) {

        String content = emailService.getTemplate(template, variables);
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
