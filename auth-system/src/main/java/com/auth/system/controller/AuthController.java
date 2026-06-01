package com.auth.system.controller;

import com.auth.system.dto.request.CompanyRegisterRequest;
import com.auth.system.dto.request.LoginRequest;
import com.auth.system.dto.request.RefreshTokenRequest;
import com.auth.system.dto.response.AuthResponse;
import com.auth.system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** Register a new company account */
    @PostMapping("/company/register")
    public ResponseEntity<AuthResponse> registerCompany(
            @Valid @RequestBody CompanyRegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCompany(req));
    }

    /** Company login */
    @PostMapping("/company/login")
    public ResponseEntity<AuthResponse> loginCompany(
            @Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.loginCompany(req));
    }

    /** User login */
    @PostMapping("/user/login")
    public ResponseEntity<AuthResponse> loginUser(
            @Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.loginUser(req));
    }

    /**
     * Revive / refresh access: exchange a (non-expired) refresh token
     * for a fresh access token + rotated refresh token.
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest req) {
        return ResponseEntity.ok(authService.refreshToken(req));
    }

    /** Logout: invalidate the supplied refresh token */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest req) {
        authService.logout(req);
        return ResponseEntity.noContent().build();
    }
}
