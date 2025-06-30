package nl.utwente.ps.inventory.api.email.provider;

import nl.utwente.ps.inventory.api.email.EmailAttachment;
import nl.utwente.ps.inventory.api.user.UserDTO;

import java.util.List;

public interface EmailProvider {

    /**
     * Send an email with an HTML body
     *
     * @param to       to who the email should be sent
     * @param subject  the subject of the email
     * @param htmlBody the body of the message
     */
    void sendEmail(UserDTO to, String subject, String htmlBody, List<EmailAttachment> attachments);

}
