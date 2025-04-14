package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.utils.ReturnDueDate;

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
     * @param email the email template
     * @return the processed template
     */
    String getProcessedTemplate(UserDTO user, TemplateEmailDTO email);

    /**
     * Send the welcome message to the given user
     *
     * @param userDTO the user to receive the welcome message
     */
    void sendWelcome(UserDTO userDTO);

    /**
     * Send the forgot password email
     *
     * @param userDTO the user to receive the welcome message
     * @param token   the password reset token
     */
    void sendForgotPassword(UserDTO userDTO, String token);

    /**
     * Send email that the users password has been changed.
     *
     * @param userDTO the user whose password has been changed
     */
    void sendPasswordChanged(UserDTO userDTO);

    /**
     * Send a login code to the user
     *
     * @param userDTO the user who can log in with the code
     * @param code    the login code
     */
    void sendLoginCode(UserDTO userDTO, Integer code);

    /**
     * Send the user a message that the items are borrowed
     *
     * @param userDTO       the user that borrowed the items
     * @param borrowedItems the items that are borrowed
     */
    void sendBorrowed(UserDTO userDTO, List<BorrowItemDTO> borrowedItems);

    /**
     * Send the user a message that the items are returned
     *
     * @param userDTO       the user that returned the items
     * @param returnedItems the items that were returned
     */
    void sendReturned(UserDTO userDTO, List<BorrowItemDTO> returnedItems);

    /**
     * Send the user a reminder email for the borrowed items
     *
     * @param userDTO       the user that borrowed the items
     * @param borrowedItems the items to remind the user about
     */
    void sendBorrowReturnReminder(UserDTO userDTO, Map<ReturnDueDate, List<BorrowItemDTO>> borrowedItems);

    /**
     * Send the user and supervisor a message that a new borrow has been requested
     *
     * @param borrowRequest  the borrow request
     * @param requestedItems the items that are requested to be borrowed
     */
    void sendBorrowRequested(BorrowRequestDTO borrowRequest, List<BorrowItemDTO> requestedItems);

    /**
     * Send a message to the user that their borrow request status has been changed
     *
     * @param borrowRequest the borrow request of which the status has been changed
     */
    void sendBorrowRequestStatusChange(BorrowRequestDTO borrowRequest);

    /**
     * Send the user and employee a message that a supervisor has been requested
     *
     * @param supervisor the supervisor request
     */
    void sendSupervisorRequested(SupervisorDTO supervisor);

    /**
     * Send the user a message that the supervisor request status has been changed (approved/rejected)
     *
     * @param supervisor the supervisor where the status has been changed
     */
    void sendSupervisorStatusChange(SupervisorDTO supervisor);

    /**
     * Send the user and employee a message that the supervisor has been removed
     *
     * @param userId     the user who removed the supervisor
     * @param supervisor the supervisor that was removed
     */
    void sendSupervisorRemoved(Integer userId, SupervisorDTO supervisor);

    /**
     * Send the user a message that their role has been changed
     *
     * @param userDTO the user whose role has been changed
     */
    void sendRoleChanged(UserDTO userDTO);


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
