package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class SupervisorNotFoundException extends RuntimeException {
    public SupervisorNotFoundException(String message) {
        super(message);
    }

    public SupervisorNotFoundException(Integer id) {
        super("Supervisor '" + id + "' does not exist");
    }
}
