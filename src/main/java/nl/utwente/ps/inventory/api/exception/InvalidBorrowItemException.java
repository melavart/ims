package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidBorrowItemException extends RuntimeException {

    public InvalidBorrowItemException(Integer index, Exception exception) {
        super("Could not borrow item at index " + index + ": " + exception.getMessage(), exception);
    }

    public InvalidBorrowItemException(Integer index, String message) {
        super("Could not borrow item at index " + index + ": " + message);
    }

}
