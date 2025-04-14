package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.SERVICE_UNAVAILABLE)
public class EmailException extends RuntimeException {
    public EmailException(String message, Exception cause) {
        super(message, cause);
    }
}
