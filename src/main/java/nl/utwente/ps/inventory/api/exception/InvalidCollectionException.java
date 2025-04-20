package nl.utwente.ps.inventory.api.exception;

public class InvalidCollectionException extends RuntimeException {
    public InvalidCollectionException(String message) {
        super(message);
    }
}
