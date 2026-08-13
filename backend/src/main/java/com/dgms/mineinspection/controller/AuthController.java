package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.dto.LoginRequest;
import com.dgms.mineinspection.dto.UserInfoResponse;
import com.dgms.mineinspection.entity.User;
import com.dgms.mineinspection.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Custom JSON login/logout endpoints (rather than Spring Security's default
 * form-login page), so the frontend can POST plain JSON and get a JSON
 * response back. Authentication itself still goes through Spring Security's
 * AuthenticationManager (which uses CustomUserDetailsService + BCrypt under
 * the hood) — this class does not reimplement authentication, it just adapts
 * it to a JSON API and manually persists the resulting SecurityContext into
 * the HttpSession via SecurityContextRepository, exactly as Spring Security's
 * own filter chain would for a traditional session-based login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpServletRequest request, HttpServletResponse response) {
        try {
            Authentication authRequest = new UsernamePasswordAuthenticationToken(req.getEmployeeId(), req.getPassword());
            Authentication authResult = authenticationManager.authenticate(authRequest);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authResult);
            SecurityContextHolder.setContext(context);
            // Persist into the HttpSession so subsequent requests (carrying the session cookie) stay authenticated.
            securityContextRepository.saveContext(context, request, response);

            User user = userRepository.findByEmployeeId(req.getEmployeeId())
                    .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            return ResponseEntity.ok(toUserInfo(user));
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "This account is inactive. Contact your system administrator."));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid Employee ID or password."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Login failed."));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        return ResponseEntity.ok(Map.of("status", "logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }
        User user = userRepository.findByEmployeeId(auth.getName())
                .orElse(null);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        return ResponseEntity.ok(toUserInfo(user));
    }

    private UserInfoResponse toUserInfo(User user) {
        return new UserInfoResponse(
                user.getEmployeeId(), user.getFullName(), user.getRole().getDisplayName(),
                user.getDepartment(), user.getMine(), user.getEmail(), user.getStatus().name()
        );
    }
}
