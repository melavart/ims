package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class DamageReportNotFoundException extends RuntimeException {
    public DamageReportNotFoundException(String message) {
        super(message);
    }

    public DamageReportNotFoundException(Integer id) {
        super("Damage report with '" + id + "' does not exist");
    }
}
