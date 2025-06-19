package com.ve.eventservice.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ve.eventservice.clients.UserClient;
import com.ve.userservice.dto.UserDTO;
import com.ve.userservice.entity.Role;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserClient userClient;

    @Override
    @CircuitBreaker(name = "USERSERVICE")
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDTO userDTO = userClient.getUserByUsername(username);
        if (userDTO == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        return new User(
            userDTO.getUsername(),
            userDTO.getPassword(),
            getAuthorities(userDTO.getRole())
        );
    }

    private Collection<? extends GrantedAuthority> getAuthorities(Role role) {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    
    public UserDTO userFallback(String name) {
        return UserDTO.builder()
                .id(null)
                .username(name)
                .email("hemanth@gmail.com")
                .password("N/A")
                .role(Role.ATTENDEE)
                .build();
    }
}
