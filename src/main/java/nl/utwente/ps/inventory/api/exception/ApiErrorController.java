package nl.utwente.ps.inventory.api.exception;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller which handles servlet errors (e.g. non-existing methods)
 * <p>
 *     When /api/error is called, an ApiErrorException is thrown with the dispatched error message.
 *     This allows the error to be handled by the GlobalExceptionHandler
 * </p>
 */
@Controller
public class ApiErrorController implements ErrorController {

    @RequestMapping("/api/error")
    public void handleError(ServletRequest request) {
        try {
            String message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE).toString();
            throw new ApiErrorException(message);
        } catch (NullPointerException _) {
            // catch null pointer exception,
            // since this means that someone tried to access /api/error directly
        }
    }

}
