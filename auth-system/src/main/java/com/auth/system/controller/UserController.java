package com.auth.system.controller;

import com.auth.system.dto.request.ChangePasswordRequest;
import com.auth.system.dto.response.UserResponse;
import com.auth.system.security.CustomUserDetails;
import com.auth.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** Get own profile */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile(
            @AuthenticationPrincipal CustomUserDetails me) {
        return ResponseEntity.ok(userService.getUserById(me.getPrincipalId()));
    }

    /** User deletes their own account */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteSelf(
            @AuthenticationPrincipal CustomUserDetails me) {
        userService.deleteSelf(me.getPrincipalId());
        return ResponseEntity.noContent().build();
    }

    /** User changes their own password */
    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal CustomUserDetails me,
            @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(me.getPrincipalId(), req);
        return ResponseEntity.noContent().build();
    }
}
