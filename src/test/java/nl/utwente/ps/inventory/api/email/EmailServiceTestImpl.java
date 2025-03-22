package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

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
    public String getTemplate(String template, Map<String, Object> variables, boolean isEmail) {
        return "";
    }

    @Override
    public void sendWelcomeMessage(UserDTO userDTO) {
        // ignored
    }
}
