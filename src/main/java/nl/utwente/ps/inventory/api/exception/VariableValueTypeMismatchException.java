package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT)
public class VariableValueTypeMismatchException extends RuntimeException {

    public VariableValueTypeMismatchException(String message) {
        super(message);
    }
}
