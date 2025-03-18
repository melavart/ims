package nl.utwente.ps.inventory.api.exception;

public class BorrowRequestNotFoundException extends RuntimeException {
    public BorrowRequestNotFoundException(Integer id) {
        super("Request borrowed with id " + id);
    }
}
