package nl.utwente.ps.inventory.middleware;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nl.utwente.ps.inventory.api.exception.GlobalExceptionHandler;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.file.AccessDeniedException;

@Component
public class ExceptionHandlerFilter extends OncePerRequestFilter {

    private final GlobalExceptionHandler globalExceptionHandler;

    public ExceptionHandlerFilter(GlobalExceptionHandler globalExceptionHandler) {

        this.globalExceptionHandler = globalExceptionHandler;
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch(AccessDeniedException e) {
            System.out.println("caught access denied: " + e.getMessage());
        } catch(RuntimeException e){
            System.out.println("caught: " + e.getMessage());
            globalExceptionHandler.setServletResponse(request, response, e);
        }
    }
}
