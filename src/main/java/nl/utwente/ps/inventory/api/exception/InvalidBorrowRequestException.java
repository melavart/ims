package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidBorrowRequestException extends RuntimeException {
    public InvalidBorrowRequestException(String message) {
        super(message);
    }
}
