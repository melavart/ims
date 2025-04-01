package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;

import java.util.List;
import java.util.Map;

/**
 * EmailService interface to ensure EmailServiceImpl and EmailServiceTestImpl contain the same public methods,
 * since this would otherwise cause issues when running the test environment.
 */
public interface EmailService {

    /**
     * Send a normal email
     *
     * @param email the email information
     */
    void sendEmail(EmailDTO email);

    /**
     * Send an email using a template
     *
     * @param email the email information
     */
    void sendTemplateEmail(TemplateEmailDTO email);

    /**
     * Get a processed email template
     *
     * @param email  the email template
     * @return the processed template
     */
    String getProcessedTemplate(UserDTO user, TemplateEmailDTO email);

    /**
     * Send the welcome message to the given user
     *
     * @param userDTO the user to receive the welcome message
     */
    void sendWelcomeMessage(UserDTO userDTO);

    /**
     * Send the forgot password email
     * @param userDTO the user to receive the welcome message
     * @param token the password reset token
     */
    void sendForgotPassword(UserDTO userDTO, String token);

    /**
     * Send email that the users password has been changed.
     * @param userDTO the user whose password has been changed
     */
    void sendPasswordChanged(UserDTO userDTO);

    /**
     * Record containing some information about an email assets
     *
     * @param emailUrl    the URL of the asset
     * @param contentType the content type of the asset
     */
    record EmailAsset(String emailUrl, String webUrl, String contentType) {
        public EmailAsset(String emailUrl, String contentType) {
            this(emailUrl, emailUrl, contentType);
        }
    }
}
