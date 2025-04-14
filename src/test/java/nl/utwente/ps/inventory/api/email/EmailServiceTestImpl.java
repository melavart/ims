package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.borrow.BorrowItemDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestDTO;
import nl.utwente.ps.inventory.api.borrow.BorrowRequestWithItemsDTO;
import nl.utwente.ps.inventory.api.supervisor.SupervisorDTO;
import nl.utwente.ps.inventory.api.user.UserDTO;
import nl.utwente.ps.inventory.utils.ReturnDueDate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * This class only exists for the test classes
 * to ensure there are no emails sent when running tests
 */
@Service
@Profile("test")
public class EmailServiceTestImpl implements EmailService {
    @Override
    public void sendEmail(EmailDTO email) {
        // ignored
    }

    @Override
    public void sendTemplateEmail(TemplateEmailDTO email) {
        // ignored
    }

    @Override
    public String getProcessedTemplate(UserDTO user, TemplateEmailDTO email) {
        return "";
    }

    @Override
    public void sendWelcome(UserDTO userDTO) {
        // ignored
    }

    @Override
    public void sendForgotPassword(UserDTO userDTO, String token) {
        // ignored
    }

    @Override
    public void sendPasswordChanged(UserDTO userDTO) {
        // ignored
    }

    @Override
    public void sendLoginCode(UserDTO userDTO, Integer code) {
        // ignored
    }

    @Override
    public void sendBorrowed(UserDTO userDTO, List<BorrowItemDTO> borrowedItems) {
        // ignored
    }

    @Override
    public void sendReturned(UserDTO userDTO, List<BorrowItemDTO> returnedItems) {
        // ignored
    }

    @Override
    public void sendBorrowReturnReminder(UserDTO userDTO, Map<ReturnDueDate, List<BorrowItemDTO>> borrowedItems) {
        // ignored
    }

    @Override
    public void sendBorrowRequested(BorrowRequestWithItemsDTO borrowRequestWithItems) {
        // ignored
    }


    @Override
    public void sendBorrowRequestStatusChange(BorrowRequestDTO borrowRequest) {
        // ignored
    }

    @Override
    public void sendSupervisorRequested(SupervisorDTO supervisor) {
        // ignored
    }

    @Override
    public void sendSupervisorStatusChange(SupervisorDTO supervisor) {
        // ignored
    }

    @Override
    public void sendSupervisorRemoved(Integer userId, SupervisorDTO supervisor) {
        // ignored
    }

    @Override
    public void sendRoleChanged(UserDTO userDTO) {
        // ignored
    }
}
