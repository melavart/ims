package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception that can be thrown when a variable does not exist
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class VariableNotFoundException extends RuntimeException {
    public VariableNotFoundException(String message) {
        super(message);
    }

    public VariableNotFoundException(Integer id) {
        super("Variable '" + id + "' does not exist");
    }

    public VariableNotFoundException(Integer id, Integer categoryId) {
        super("Variable '" + id + "' does not exist in category '" + categoryId + "'");
    }
}
