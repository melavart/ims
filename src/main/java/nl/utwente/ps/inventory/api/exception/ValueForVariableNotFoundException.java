package nl.utwente.ps.inventory.api.exception;

public class ValueForVariableNotFoundException extends RuntimeException {
    public ValueForVariableNotFoundException(String message) {
        super(message);
    }
}
