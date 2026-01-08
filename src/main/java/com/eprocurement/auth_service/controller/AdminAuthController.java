package com.eprocurement.auth_service.controller;

import com.eprocurement.auth_service.dto.ApiResponse;
import com.eprocurement.auth_service.dto.SecurityConfigDto;
import com.eprocurement.auth_service.dto.SessionDto;
import com.eprocurement.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthService authService;

    @PostMapping("/users/{userId}/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@PathVariable UUID userId) {
        String tempPass = authService.adminResetPassword(userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .status("SUCCESS")
                .message("Password reset. User must change on next login.")
                .data(tempPass)
                .build());
    }

    @PostMapping("/users/{userId}/unlock")
    public ResponseEntity<ApiResponse> unlockUser(@PathVariable UUID userId) {
        authService.adminUnlockUser(userId);
        return ResponseEntity.ok(ApiResponse.builder()
                .status("UNLOCKED")
                .message("User account unlocked. Failed attempt counter reset.")
                .build());
    }

    @GetMapping("/sessions")
    public ResponseEntity<ApiResponse> listSessions(@RequestParam(required = false) String role) {
        // Placeholder implementation
        List<SessionDto> sessions = Collections.emptyList();
        return ResponseEntity.ok(ApiResponse.builder()
                .status("SUCCESS")
                .data(sessions)
                .build());
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<ApiResponse> killSession(@PathVariable String sessionId) {
        authService.adminKillSession(sessionId);
        return ResponseEntity.ok(ApiResponse.builder()
                .status("SUCCESS")
                .message("Session terminated")
                .build());
    }

    @PutMapping("/config")
    public ResponseEntity<ApiResponse> updateConfig(@RequestBody SecurityConfigDto config) {
        // Placeholder for config update
        return ResponseEntity.ok(ApiResponse.builder()
                .status("SUCCESS")
                .message("Configuration updated")
                .data(config)
                .build());
    }
}
