package com.auth.system.service;

import com.auth.system.dto.request.ChangePasswordRequest;
import com.auth.system.dto.request.CreateUserRequest;
import com.auth.system.dto.request.UpdateUserRequest;
import com.auth.system.dto.response.UserResponse;
import com.auth.system.entity.AppUser;
import com.auth.system.entity.Company;
import com.auth.system.entity.RefreshToken;
import com.auth.system.exception.BadRequestException;
import com.auth.system.exception.ResourceNotFoundException;
import com.auth.system.repository.AppUserRepository;
import com.auth.system.repository.CompanyRepository;
import com.auth.system.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    // ── Company-managed operations ───────────────────────────────────────────

    @Transactional
    public UserResponse createUser(UUID companyId, CreateUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        AppUser user = AppUser.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .company(company)
                .build();
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getCompanyUsers(UUID companyId) {
        return userRepository.findAllByCompany_CompanyId(companyId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID userId, UUID companyId) {
        return toResponse(findUserForCompany(userId, companyId));
    }

    @Transactional
    public UserResponse updateUser(UUID userId, UUID companyId, UpdateUserRequest req) {
        AppUser user = findUserForCompany(userId, companyId);

        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(req.getEmail())) {
                throw new BadRequestException("Email already in use");
            }
            user.setEmail(req.getEmail());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(UUID userId, UUID companyId) {
        AppUser user = findUserForCompany(userId, companyId);
        revokeRefreshTokens(user.getEmail());
        userRepository.delete(user);
    }

    // ── User self-service ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        return toResponse(findOrThrow(userId));
    }

    @Transactional
    public void deleteSelf(UUID userId) {
        AppUser user = findOrThrow(userId);
        revokeRefreshTokens(user.getEmail());
        userRepository.delete(user);
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest req) {
        AppUser user = findOrThrow(userId);
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private AppUser findOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AppUser findUserForCompany(UUID userId, UUID companyId) {
        return userRepository.findByUserIdAndCompany_CompanyId(userId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found in your company"));
    }

    private void revokeRefreshTokens(String email) {
        refreshTokenRepository.deleteByPrincipalEmailAndType(email, RefreshToken.PrincipalType.USER);
    }

    private UserResponse toResponse(AppUser u) {
        return UserResponse.builder()
                .userId(u.getUserId())
                .email(u.getEmail())
                .companyId(u.getCompany().getCompanyId())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
