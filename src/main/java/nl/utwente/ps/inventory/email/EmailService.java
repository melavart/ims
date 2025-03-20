package nl.utwente.ps.inventory.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.api.user.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;



    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Send the welcome message to the given user
     * @param userDTO the user to receive the welcome message
     */
    public void sendWelcomeMessage(UserDTO userDTO) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message);

            // TODO change this when we have implemented more security things
            // only send mails when they are from an utwente.nl account
            if (!userDTO.getEmail().endsWith("utwente.nl")) return;

            helper.setTo(userDTO.getEmail());

            helper.setSubject("Welcome to the PS Inventory System");
            helper.setText(String.format("""
                    Welcome to the PS Inventory System %s.
                    """, userDTO.getFirstName()),true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

    }

}
