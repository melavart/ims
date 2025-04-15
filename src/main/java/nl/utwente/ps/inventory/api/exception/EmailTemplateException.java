package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class EmailTemplateException extends RuntimeException {
    public EmailTemplateException(String template, Exception cause) {
        super("Something went wrong while processing template '" + template + "'.", cause);
    }
}
