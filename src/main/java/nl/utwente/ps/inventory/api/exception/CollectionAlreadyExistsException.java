package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT)
public class CollectionAlreadyExistsException extends RuntimeException {
    public CollectionAlreadyExistsException(String name) {
        super("Collection'" + name + "' does already exist");
    }
}
