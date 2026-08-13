package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.dto.InspectionDetailResponse;
import com.dgms.mineinspection.dto.InspectionSubmitRequest;
import com.dgms.mineinspection.dto.InspectionSummaryResponse;
import com.dgms.mineinspection.dto.StageUpdateRequest;
import com.dgms.mineinspection.entity.User;
import com.dgms.mineinspection.repository.UserRepository;
import com.dgms.mineinspection.service.InspectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionService inspectionService;
    private final UserRepository userRepository;

    public InspectionController(InspectionService inspectionService, UserRepository userRepository) {
        this.inspectionService = inspectionService;
        this.userRepository = userRepository;
    }

    /**
     * Phase 5: real backend authorization, not just frontend hiding. Only
     * Mine Inspection Officer and Admin may submit inspections. The role is
     * looked up from the AUTHENTICATED session (Authentication.getName() is
     * the employeeId, set by CustomUserDetailsService), never trusted from
     * request input — there is no role field on InspectionSubmitRequest to
     * spoof in the first place.
     */
    @PostMapping
    public ResponseEntity<?> submit(@Valid @RequestBody InspectionSubmitRequest request, Authentication authentication) {
        User user = currentUser(authentication);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        String role = user.getRole().getDisplayName();
        if (!role.equals("Mine Inspection Officer") && !role.equals("Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Role '" + role + "' is not permitted to submit inspections."));
        }
        InspectionDetailResponse response = inspectionService.submit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<InspectionSummaryResponse> listAll() {
        return inspectionService.listAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InspectionDetailResponse> getOne(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(inspectionService.getDetail(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Phase 5 fix: previously trusted a client-supplied `role` field in the
     * request body — a real authorization gap, since any caller could claim
     * to be "Safety Officer" regardless of who they actually logged in as.
     * Now the role used for the WorkflowStage.requiredRole() permission check
     * (inside InspectionService.advanceStage) is derived from the
     * AUTHENTICATED session. The request body's role field is still accepted
     * for backward compatibility with the DTO shape, but is no longer trusted
     * for the actual authorization decision.
     */
    @PatchMapping("/{id}/stage")
    public ResponseEntity<?> advanceStage(@PathVariable Long id, @Valid @RequestBody StageUpdateRequest request, Authentication authentication) {
        User user = currentUser(authentication);
        if (user == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        String authenticatedRole = user.getRole().getDisplayName();
        try {
            InspectionSummaryResponse updated = inspectionService.advanceStage(id, authenticatedRole);
            return ResponseEntity.ok(updated);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        }
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) return null;
        return userRepository.findByEmployeeId(authentication.getName()).orElse(null);
    }
}
