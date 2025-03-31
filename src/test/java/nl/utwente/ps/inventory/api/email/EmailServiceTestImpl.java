package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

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
    public void sendWelcomeMessage(UserDTO userDTO) {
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


}
