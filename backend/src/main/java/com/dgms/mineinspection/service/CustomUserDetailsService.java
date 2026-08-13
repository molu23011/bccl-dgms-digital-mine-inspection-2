package com.dgms.mineinspection.service;

import com.dgms.mineinspection.entity.User;
import com.dgms.mineinspection.entity.enums.UserStatus;
import com.dgms.mineinspection.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Bridges our own User entity into Spring Security's authentication mechanism.
 * "Username" here is the employeeId. INACTIVE users are rejected at this layer
 * (Spring Security's DaoAuthenticationProvider checks UserDetails.isEnabled()).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String employeeId) throws UsernameNotFoundException {
        User user = userRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with employee ID: " + employeeId));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmployeeId())
                .password(user.getPasswordHash())
                .disabled(user.getStatus() != UserStatus.ACTIVE)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .build();
    }
}
