package nl.utwente.ps.inventory.api.user;

import nl.utwente.ps.inventory.database.Role;
import nl.utwente.ps.inventory.database.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        switch (user.getRole().getValue()) {
            case 2: // Admin
                authorities.add(new SimpleGrantedAuthority(Role.ADMIN.getName()));
                authorities.add(new SimpleGrantedAuthority(Role.EMPLOYEE.getName()));
                break;
            case 1: // Employee
                authorities.add(new SimpleGrantedAuthority(Role.EMPLOYEE.getName()));
                break;
            default: // Guest
                authorities.add(new SimpleGrantedAuthority(Role.GUEST.getName()));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }
}
