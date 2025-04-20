package nl.utwente.ps.inventory.api.exception;

public class InvalidCollectionTypeException extends RuntimeException {
    public InvalidCollectionTypeException(String message) {
        super(message);
    }
}
