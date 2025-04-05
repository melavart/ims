package nl.utwente.ps.inventory.api.exception;

public class DamageReportAlreadyExistsException extends RuntimeException {
  public DamageReportAlreadyExistsException(String message) {
    super(message);
  }
}
