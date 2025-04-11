package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.api.exception.JwtTokenException;
import nl.utwente.ps.inventory.database.User;
import nl.utwente.ps.inventory.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new JwtTokenException("Invalid credentials"));

        return new CustomUserDetails(user);
    }
}
