package nl.utwente.ps.inventory.middleware;

import nl.utwente.ps.inventory.api.user.CustomUserDetailsService;
import nl.utwente.ps.inventory.database.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    @Value("${security.enabled:true}")
    private boolean securityEnabled;

    public SecurityConfiguration(JwtService jwtService, CustomUserDetailsService customUserDetailsService) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, Environment environment) throws Exception {
        httpSecurity.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    // for all api requests, auth is required, except when it is disabled for dev/test profiles
                    if (environment.matchesProfiles("dev", "test") && !securityEnabled) {
                        auth.anyRequest().permitAll(); // allow all requests
                    } else {
                        // default configuration
                        auth.requestMatchers("/api", "/api/error").permitAll()  // no authentication required
                                .requestMatchers("/api/user/login", "/api/user/signup",
                                        "/api/user/forgotPassword" ,"/api/user/resetPassword").permitAll()  // endpoints before login
                                .requestMatchers("/api/**").authenticated()  // authentication required for all other api endpoints
                                .anyRequest().permitAll();  // non-api requests (frontend pictures, etc.) are accessible by everyone
                    }
                })
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .accessDeniedPage("/")
                )
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, customUserDetailsService), UsernamePasswordAuthenticationFilter.class);
        return httpSecurity.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(customUserDetailsService).passwordEncoder(passwordEncoder());
        return authenticationManagerBuilder.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
