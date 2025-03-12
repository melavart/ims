package nl.utwente.ps.inventory.api.exception;

/**
 * Exception that is thrown when /api/error is requested
 */
public class ApiErrorException extends RuntimeException {

    public ApiErrorException(String message) {
        super(message);
    }


}
