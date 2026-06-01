package com.auth.system.controller;

import com.auth.system.dto.request.CreateUserRequest;
import com.auth.system.dto.request.UpdateCompanyRequest;
import com.auth.system.dto.request.UpdateUserRequest;
import com.auth.system.dto.response.CompanyResponse;
import com.auth.system.dto.response.UserResponse;
import com.auth.system.security.CustomUserDetails;
import com.auth.system.service.CompanyService;
import com.auth.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final UserService userService;

    // ── Company self-management ──────────────────────────────────────────────

    @GetMapping("/me")
    public ResponseEntity<CompanyResponse> getProfile(
            @AuthenticationPrincipal CustomUserDetails me) {
        return ResponseEntity.ok(companyService.getCompany(me.getPrincipalId()));
    }

    @PutMapping("/me")
    public ResponseEntity<CompanyResponse> updateProfile(
            @AuthenticationPrincipal CustomUserDetails me,
            @Valid @RequestBody UpdateCompanyRequest req) {
        return ResponseEntity.ok(companyService.updateCompany(me.getPrincipalId(), req));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCompany(
            @AuthenticationPrincipal CustomUserDetails me) {
        companyService.deleteCompany(me.getPrincipalId());
        return ResponseEntity.noContent().build();
    }

    // ── User management (company owns users) ─────────────────────────────────

    @PostMapping("/me/users")
    public ResponseEntity<UserResponse> createUser(
            @AuthenticationPrincipal CustomUserDetails me,
            @Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(me.getPrincipalId(), req));
    }

    @GetMapping("/me/users")
    public ResponseEntity<List<UserResponse>> listUsers(
            @AuthenticationPrincipal CustomUserDetails me) {
        return ResponseEntity.ok(userService.getCompanyUsers(me.getPrincipalId()));
    }

    @GetMapping("/me/users/{userId}")
    public ResponseEntity<UserResponse> getUser(
            @AuthenticationPrincipal CustomUserDetails me,
            @PathVariable UUID userId) {
        return ResponseEntity.ok(userService.getUser(userId, me.getPrincipalId()));
    }

    @PutMapping("/me/users/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @AuthenticationPrincipal CustomUserDetails me,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(userService.updateUser(userId, me.getPrincipalId(), req));
    }

    @DeleteMapping("/me/users/{userId}")
    public ResponseEntity<Void> deleteUser(
            @AuthenticationPrincipal CustomUserDetails me,
            @PathVariable UUID userId) {
        userService.deleteUser(userId, me.getPrincipalId());
        return ResponseEntity.noContent().build();
    }
}
