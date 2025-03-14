package nl.utwente.ps.inventory.api.exception;

public class BorrowItemNotFoundException extends RuntimeException {
    public BorrowItemNotFoundException(int id) {
        super("Borrow Item" + id + "not found");
    }

}
