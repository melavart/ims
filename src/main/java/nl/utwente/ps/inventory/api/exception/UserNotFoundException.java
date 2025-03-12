package nl.utwente.ps.inventory.api.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(Integer id) { super("User '" + id + "' does not exist");}
}
