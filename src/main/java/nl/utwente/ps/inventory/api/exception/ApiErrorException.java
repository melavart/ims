package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception that is thrown when /api/error is requested
 */
@ResponseStatus(value = HttpStatus.CONFLICT)
public class ApiErrorException extends RuntimeException {

    public ApiErrorException(String message) {
        super(message);
    }


}
