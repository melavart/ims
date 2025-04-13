package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidBorrowItemRequestException extends RuntimeException {

    public InvalidBorrowItemRequestException(Integer index, Exception exception) {
        super("Could not borrow item at index " + index + ": " + exception.getMessage(), exception);
    }

    public InvalidBorrowItemRequestException(Integer index, String message) {
        super("Could not borrow item at index " + index + ": " + message);
    }

}
