package nl.utwente.ps.inventory.api.exception;

public class ItemNotFoundException extends RuntimeException {
    public ItemNotFoundException(String message) {
        super(message);
    }

    public ItemNotFoundException(Integer id) {
        super("Item '" + id + "' does not exist");
    }
}
