package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class OneTimePasswordException extends RuntimeException {
    public OneTimePasswordException(String message) {
        super(message);
    }

    public OneTimePasswordException() {
        super("Invalid or expired one time password");
    }
}
