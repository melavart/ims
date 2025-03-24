package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class BorrowRequestNotFoundException extends RuntimeException {
    public BorrowRequestNotFoundException(Integer id) {
        super("Request borrowed with id " + id);
    }
}
