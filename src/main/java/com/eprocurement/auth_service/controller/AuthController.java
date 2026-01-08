package com.eprocurement.auth_service.controller;

import com.eprocurement.auth_service.dto.LoginRequest;
import com.eprocurement.auth_service.dto.MfaVerificationRequest;
import com.eprocurement.auth_service.dto.RefreshTokenRequest;
import com.eprocurement.auth_service.dto.TokenResponse;
import com.eprocurement.auth_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshTokenRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mfa/verify")
    public ResponseEntity<Boolean> verifyMfa(@RequestBody MfaVerificationRequest request) {
        return ResponseEntity.ok(authService.verifyMfa(request.getCode(), request.getTempToken()));
    }
}
