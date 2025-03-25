package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class EmailTemplateNotFoundException extends RuntimeException {
    public EmailTemplateNotFoundException(String template) {
        super("Template '" + template + "' does not exist");
    }
}
