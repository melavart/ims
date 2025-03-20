package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT)
public class SupervisorAlreadyExistsException extends RuntimeException {
    public SupervisorAlreadyExistsException(String message) {
        super(message);
    }
}
