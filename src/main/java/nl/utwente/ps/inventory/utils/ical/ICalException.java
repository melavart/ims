package nl.utwente.ps.inventory.utils.ical;

/**
 * Exception thrown when the ICal body could not be generated
 */
public class ICalException extends RuntimeException {
    public ICalException(String message) {
        super(message);
    }
}
