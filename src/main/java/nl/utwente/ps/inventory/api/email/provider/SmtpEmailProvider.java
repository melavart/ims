package nl.utwente.ps.inventory.api.email.provider;

import jakarta.mail.internet.MimeMessage;
import nl.utwente.ps.inventory.api.email.EmailAttachment;
import nl.utwente.ps.inventory.api.exception.EmailException;
import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnExpression("${spring.mail.enabled:false} && '${spring.mail.provider}' == 'smtp'")
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender emailSender;

    @Autowired
    public SmtpEmailProvider(JavaMailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void sendEmail(UserDTO to, String subject, String htmlBody, List<EmailAttachment> attachments) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            for (EmailAttachment attachment : attachments) {
                helper.addAttachment(attachment.getName(), attachment.getAttachment(), attachment.getContentType());
            }

            emailSender.send(message);
        } catch (Exception e) {
            throw new EmailException("Something went wrong while sending the email.", e);
        }
    }
}
