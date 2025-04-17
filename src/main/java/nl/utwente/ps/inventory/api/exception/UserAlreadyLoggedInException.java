package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class UserAlreadyLoggedInException extends RuntimeException {
    public UserAlreadyLoggedInException() {
        super("The user is already logged in.");
    }
}
