package nl.utwente.ps.inventory.api.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nl.utwente.ps.inventory.api.exception.EmailException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    /**
     * List containing all emails that can be used to send emails to.
     * If an email is given that is not in this list, no email will be sent.
     * TODO remove this when we start to use valid users
     */
    private static final List<String> validEmails = List.of(
            "l.alfing@student.utwente.nl",
            "n.z.guldali@student.utwente.nl",
            "r.t.g.hannink@student.utwente.nl",
            "duongthuhuyen@student.utwente.nl",
            "m.vartic@student.utwente.nl",
            "j.b.hebbink@student.utwente.nl"
    );


    private final JavaMailSender emailSender;
    private final TemplateEngine templateEngine;


    public EmailService(JavaMailSender emailSender, TemplateEngine templateEngine) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;

    }

    private void sendHtmlMessage(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            emailSender.send(message);
        } catch (MessagingException e) {
            throw new EmailException(e.getMessage());
        }
    }

    public void sendEmail(EmailDTO email) {

        sendHtmlMessage(email.getTo(), email.getSubject(), email.getMessage());
    }

    public void sendTemplateEmail(TemplateEmailDTO email) {

        String content = getTemplate(email.getTemplate(), email.getVariables());
        sendHtmlMessage(email.getTo(), email.getSubject(), content);

    }

    public String getTemplate(String template, Map<String, Object> variables) {

        Context context = new Context();
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }

        return templateEngine.process(template, context);
    }

    /**
     * Check if the user's email is valid.
     */
    private boolean hasValidEmail(UserDTO user) {
        return validEmails.contains(user.getEmail().toLowerCase());
    }

    /**
     * Send the welcome message to the given user
     *
     * @param userDTO the user to receive the welcome message
     */
    public void sendWelcomeMessage(UserDTO userDTO) {
        if (!hasValidEmail(userDTO)) return;


        Context context = new Context();
        context.setVariable("recipientName", userDTO.getFirstName());
        String htmlContent = templateEngine.process("welcome", context);


        sendHtmlMessage(
                userDTO.getEmail(),
                "Welcome to the PS Inventory System",
                htmlContent
        );
    }

}
