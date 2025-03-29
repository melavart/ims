package nl.utwente.ps.inventory.api.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nl.utwente.ps.inventory.api.exception.EmailException;
import nl.utwente.ps.inventory.api.exception.EmailTemplateNotFoundException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("!test")
public class EmailServiceImpl implements EmailService {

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

    private final UserService userService;


    /**
     * Map containing all the available email assets
     * TODO change the URL's to those of our site
     *
     * <p>
     * To add drive links:
     * <ul>
     *      <li>Copy a public share emailUrl (e.g. https://drive.google.com/file/d/1W6ReQxRipoovorqQ55n66HZTPp8dxVsQ/view?usp=drive_link)</li>
     *      <li>Get the id (the part in between /d/.../view)</li>
     *      <li>Put the ID in the following URL: https://drive.google.com/uc?export=view&id=...</li>
     * </ul>
     */
    private final Map<String, EmailAsset> emailAssets = Map.of(
            "logo", new EmailAsset("https://drive.google.com/uc?export=view&id=1W6ReQxRipoovorqQ55n66HZTPp8dxVsQ", "/logo.png", "image/png"),
            "logo_text", new EmailAsset("https://drive.google.com/uc?export=view&id=1_9IlRo6GG_wQZnkSffSLnInXgXSzDS_A", "/logo_text.png", "image/png")
    );

    /**
     * Map containing all available templates and their variables
     */
    private final Map<String, EmailTemplate> emailTemplates = Map.of(
            "default", new EmailTemplate("default", List.of("message")),
            "welcome", new EmailTemplate("welcome", List.of()),
            "email", new EmailTemplate("email", List.of()),
            "email-inlined", new EmailTemplate("email-inlined", List.of())
    );


    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    public EmailServiceImpl(JavaMailSender emailSender, TemplateEngine templateEngine, UserService userService) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
        this.userService = userService;
    }

    private void sendHtmlMessage(UserDTO to, String subject, String htmlBody) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            emailSender.send(message);
        } catch (MessagingException e) {
            throw new EmailException(e.getMessage());
        }
    }

    @Override
    public void sendEmail(EmailDTO email) {
        UserDTO user = userService.findUserById(email.getUserId());

        sendHtmlMessage(user, email.getSubject(), email.getMessage());
    }

    @Override
    public void sendTemplateEmail(TemplateEmailDTO email) {

        UserDTO user = userService.findUserById(email.getUserId());

        // an email should be created, so process for email
        String content = getProcessedTemplateInternal(user, email.getTemplate(), email.getVariables(), true);
        sendHtmlMessage(user, email.getSubject(), content);

    }

    @Override
    public String getProcessedTemplate(UserDTO user, String template, Map<String, Object> variables) {
        // this call can only be made by the API controller, so process the template for a web browser
        return getProcessedTemplateInternal(user, template, variables, false);
    }

    /**
     * Internal processing of a template unique to this implementation
     *
     * @param template  the template name
     * @param variables the variables to set
     * @param isEmail   if the template should be rendered for email or for a web browser
     * @return the processed template
     */
    private String getProcessedTemplateInternal(UserDTO user, String template, Map<String, Object> variables, boolean isEmail) {

        if (!emailTemplates.containsKey(template)) {
            throw new EmailTemplateNotFoundException(template);
        }

        Context context = new Context();
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        context.setVariable("isEmail", isEmail);

        //
        Map<String, String> assets = new HashMap<>();
        for (Map.Entry<String, EmailAsset> entry : emailAssets.entrySet()) {
            if (isEmail) assets.put(entry.getKey(), entry.getValue().emailUrl());
            else assets.put(entry.getKey(), entry.getValue().webUrl());
        }

        context.setVariable("assets", assets);
        context.setVariable("user", user);


        return templateEngine.process(template, context);
    }

    /**
     * Check if the user's email is valid.
     */
    private boolean hasValidEmail(UserDTO user) {
        return validEmails.contains(user.getEmail().toLowerCase());
    }

    @Override
    public void sendWelcomeMessage(UserDTO userDTO) {
        if (!hasValidEmail(userDTO)) return;

        // create the welcome template email
        TemplateEmailDTO email = new TemplateEmailDTO(
                userDTO.getId(),
                "Welcome to the PS Inventory System",
                "welcome",
                Map.of()
        );

        // send the template
        sendTemplateEmail(email);
    }

    @Override
    public List<EmailTemplate> getEmailTemplates() {
        return emailTemplates.values().stream().toList();
    }


}
