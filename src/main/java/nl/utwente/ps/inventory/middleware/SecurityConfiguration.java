package nl.utwente.ps.inventory.middleware;

import nl.utwente.ps.inventory.api.user.CustomUserDetailsService;
import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfiguration {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfiguration(JwtService jwtService, CustomUserDetailsService customUserDetailsService) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, Environment environment) throws Exception {
        httpSecurity.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    // for all api requests, auth is required, except when the dev profile is activated.
                    if (environment.matchesProfiles("dev")) {
                        auth.anyRequest().permitAll(); // allow any non-api requests
                    } else {
                        auth.requestMatchers("/api", "/api/error").permitAll() // no authentication required
                                .requestMatchers("/api/user/login", "/api/user/signup",
                                        "/api/user/forgotPassword" ,"/api/user/resetPassword").permitAll()  // endpoints before login
                                .requestMatchers("/api/user/*/role").hasAuthority(Role.ADMIN.getName())
                                .requestMatchers("/api/user/**").authenticated()
                                .anyRequest().permitAll();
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
