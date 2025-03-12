package nl.utwente.ps.inventory.api.exception;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(String message) {
        super(message);
    }

    public RoleNotFoundException(Integer id) {super("Role '" + id + "' does not exist");}
}
