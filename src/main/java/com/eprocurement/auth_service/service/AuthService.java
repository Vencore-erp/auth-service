package com.eprocurement.auth_service.service;

import com.eprocurement.auth_service.config.JwtUtil;
import com.eprocurement.auth_service.dto.LoginRequest;
import com.eprocurement.auth_service.dto.TokenResponse;
import com.eprocurement.auth_service.dto.UserDto;
import com.eprocurement.auth_service.entity.RefreshToken;
import com.eprocurement.auth_service.entity.User;
import com.eprocurement.auth_service.repository.RefreshTokenRepository;
import com.eprocurement.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final RefreshTokenRepository refreshTokenRepository;
        private final JwtUtil jwtUtil;
        private final AuthenticationManager authenticationManager;
        private final CustomUserDetailsService userDetailsService;

        @Value("${application.security.jwt.expiration}")
        private long jwtExpiration;

        public TokenResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

                User user = userRepository.findByUsername(request.getUsername())
                                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
                String accessToken = jwtUtil.generateToken(userDetails);
                String refreshToken = jwtUtil.generateRefreshToken(userDetails);

                saveRefreshToken(user, refreshToken);

                return TokenResponse.builder()
                                .accessToken(accessToken)
                                .refreshToken(refreshToken)
                                .tokenType("Bearer")
                                .expiresIn(jwtExpiration / 1000)
                                .user(UserDto.builder()
                                                .id(user.getId())
                                                .username(user.getUsername())
                                                .email(user.getEmail())
                                                .roles(user.getRoles().stream()
                                                                .map(role -> role.getName())
                                                                .collect(Collectors.toSet()))
                                                .build())
                                .build();
        }

        private void saveRefreshToken(User user, String token) {
                RefreshToken refreshToken = RefreshToken.builder()
                                .user(user)
                                .tokenHash(token) // In real app, hash this!
                                .expiresAt(Instant.now().plusMillis(refreshExpiration))
                                .isRevoked(false)
                                .build();
                refreshTokenRepository.save(refreshToken);
        }

        public TokenResponse refreshToken(String refreshTokenStr) {
                RefreshToken storedToken = refreshTokenRepository.findByTokenHash(refreshTokenStr)
                                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

                if (storedToken.isRevoked() || storedToken.getExpiresAt().isBefore(Instant.now())) {
                        throw new RuntimeException("Refresh token expired or revoked");
                }

                User user = storedToken.getUser();
                UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
                String newAccessToken = jwtUtil.generateToken(userDetails);

                return TokenResponse.builder()
                                .accessToken(newAccessToken)
                                .refreshToken(refreshTokenStr) // Rotate if needed
                                .tokenType("Bearer")
                                .expiresIn(jwtExpiration / 1000)
                                .build();
        }

        public void logout(String refreshTokenStr) {
                refreshTokenRepository.findByTokenHash(refreshTokenStr)
                                .ifPresent(token -> {
                                        token.setRevoked(true);
                                        refreshTokenRepository.save(token);
                                });
        }

        public boolean verifyMfa(String code, String tempToken) {
                // Placeholder: In real app, verify TOTP against user secret
                return "123456".equals(code);
        }

        // --- Admin Logic ---

        public String adminResetPassword(UUID userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                // Logic to generate temp password & set flag
                String tempPass = "TempPass123!"; // Generate random in prod
                // user.setPasswordHash(passwordEncoder.encode(tempPass));
                // user.setMustChangePassword(true);
                // userRepository.save(user);
                return tempPass;
        }

        public void adminUnlockUser(UUID userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                user.setLockedUntil(null);
                user.setFailedAttempts(0);
                userRepository.save(user);
        }

        // Placeholder for Session Management (needs Redis integration usually)
    public void adminKillSession(String sessionId) {
        // Remove from Redis / Revoke token
    }
