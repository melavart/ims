package nl.utwente.ps.inventory.api.exception;

import nl.utwente.ps.inventory.database.TypeVar;
import nl.utwente.ps.inventory.database.VariableType;

public class VariableValueTypeMismatchException extends RuntimeException {

    public VariableValueTypeMismatchException(String message) {
        super(message);
    }
}
