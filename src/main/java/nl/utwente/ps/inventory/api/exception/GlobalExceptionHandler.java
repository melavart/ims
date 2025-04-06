package nl.utwente.ps.inventory.api.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Controller which handles all exceptions thrown in the api controllers
 *
 * <p>
 * The handler returns in all cases a JSON response containing:
 *     <ul>
 *          <li>title - The error title</li>
 *          <li>status - The HTTP status</li>
 *          <li>detail - Error message</li>
 *          <li>instance - URI where the error originated</li>
 *     </ul>
 *     The result is based upon the result of Jackson which is returned when an invalid data type is given.
 * </p>
 */
@ControllerAdvice(basePackages = "nl.utwente.ps.inventory.api")
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @ExceptionHandler(ApiErrorException.class)
    public ResponseEntity<JsonNode> handleApiError(ApiErrorException ex, HttpServletRequest request) {

        // parse the status from the request attributes
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        HttpStatus statusCode = status == null ? HttpStatus.INTERNAL_SERVER_ERROR :
                HttpStatus.valueOf(Integer.parseInt(status.toString()));

        // retrieve the error request instance
        String instance = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI).toString();

        // return the response
        return handleStatusException(ex, statusCode, instance);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<JsonNode> handleAllExceptions(Exception ex, HttpServletRequest request) {
        ResponseStatus responseStatusAnnotation = ex.getClass().getAnnotation(ResponseStatus.class);

        // handle unexpected error
        HttpStatus status;
        if (responseStatusAnnotation == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        } else {
            status = responseStatusAnnotation.value();
        }

        String instance = request.getRequestURI();
        return handleStatusException(ex, status, instance);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        BindingResult result = ex.getBindingResult();
        StringBuilder errors = new StringBuilder();
        result.getFieldErrors().forEach(error ->
                errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append(", ")
        );
        return new ResponseEntity<>(errors.toString(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Construct a status exception using the Exception, HTTPStatus and instance.
     *
     * @return the resulting JSON response
     */
    private ResponseEntity<JsonNode> handleStatusException(Exception ex, HttpStatus status, String instance) {
        ObjectNode responseBody = objectMapper.createObjectNode();
        responseBody.put("title", status.getReasonPhrase());
        responseBody.put("status", status.value());
        responseBody.put("instance", instance);

        // do not show server errors in the HTTP response
        if (status.is5xxServerError()) {
            responseBody.put("detail", "Something went wrong. See the server logs for more information.");
            logger.error(ex.getMessage(), ex);
        } else {
            responseBody.put("detail", ex.getMessage());
        }


        return ResponseEntity.status(status).body(responseBody);
    }
}
