package nl.utwente.ps.inventory.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT)
public class DamageReportAlreadyExistsException extends RuntimeException {
    public DamageReportAlreadyExistsException(String userName, String itemName) {
        super("Damage report for " + itemName + " made by user " + userName + " already exists");
    }
}

