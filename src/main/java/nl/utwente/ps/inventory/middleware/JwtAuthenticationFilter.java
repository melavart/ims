package nl.utwente.ps.inventory.middleware;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import nl.utwente.ps.inventory.api.exception.JwtTokenException;
import nl.utwente.ps.inventory.api.exception.UserAlreadyLoggedInException;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final Environment environment;

    private final Set<String> authorizationFreePaths = new HashSet<>(Arrays.asList(
            "/api", "/api/error"
    ));

    private final Set<String> preAuthorizationPaths = new HashSet<>(Arrays.asList(
            "/api/user/login", "/api/user/signup",
            "/api/user/forgotPassword" ,"/api/user/resetPassword",
            "/api/user/otp/request", "/api/user/otp/login"
    ));

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService, Environment environment) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.environment = environment;
    }

    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull FilterChain filterChain) throws ServletException, IOException {

        // Continue filterChain when the request does not require a token
        String path = request.getRequestURI();
        if (!path.startsWith("/api") || authorizationFreePaths.contains(path) || environment.matchesProfiles("test")) {
            filterChain.doFilter(request, response);
            return;
        }


        // check if it is a preAuth or other path
        boolean isPreAuthPath = preAuthorizationPaths.contains(path);

        // Extract the JWT token from the Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (isPreAuthPath) {
                filterChain.doFilter(request, response);
                return;
            }

            throw new JwtTokenException();
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix
        try {
            // Validate the JWT and extract id
            if (jwtService.validateToken(token)) {
                String email = jwtService.getEmailFromJWT(token);

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Load UserDetails object
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                    // Create an authentication token
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication in SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }

        } catch (Exception e) {
            if (isPreAuthPath) {
                filterChain.doFilter(request, response);
                return;
            }

            // rethrow the exception, since user is not logged in
            if (e instanceof UsernameNotFoundException) {
                throw new JwtTokenException("Invalid credentials");
            } else {
                throw e;
            }
        }

        // user is authenticated, however they try to access a page
        // which is only available before they are authenticated
        if (isPreAuthPath) {
            throw new UserAlreadyLoggedInException();
        }

        // continue through the filter chain
        filterChain.doFilter(request, response);
    }
}
