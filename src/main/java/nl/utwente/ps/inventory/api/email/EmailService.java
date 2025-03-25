package nl.utwente.ps.inventory.api.email;

import nl.utwente.ps.inventory.api.user.UserDTO;

import java.util.Map;

public interface EmailService {

    void sendEmail(EmailDTO email);

    void sendTemplateEmail(TemplateEmailDTO email);

    String getTemplate(String template, Map<String, Object> variables, boolean isEmail);

    void sendWelcomeMessage(UserDTO userDTO);

}
