package nl.utwente.ps.inventory.api.collection;

public class InvalidCollectionTypeException extends RuntimeException {
    public InvalidCollectionTypeException(String message) {
        super(message);
    }
}
