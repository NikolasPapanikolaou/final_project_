package com.auth.system.service;

import com.auth.system.dto.request.CompanyRegisterRequest;
import com.auth.system.dto.request.LoginRequest;
import com.auth.system.dto.request.RefreshTokenRequest;
import com.auth.system.dto.response.AuthResponse;
import com.auth.system.entity.Company;
import com.auth.system.entity.RefreshToken;
import com.auth.system.exception.BadRequestException;
import com.auth.system.repository.CompanyRepository;
import com.auth.system.repository.RefreshTokenRepository;
import com.auth.system.security.CustomUserDetails;
import com.auth.system.security.CustomUserDetailsService;
import com.auth.system.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final CompanyRepository companyRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    // ── Company registration ─────────────────────────────────────────────────

    @Transactional
    public AuthResponse registerCompany(CompanyRegisterRequest req) {
        if (companyRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        Company company = Company.builder()
                .companyName(req.getCompanyName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();
        companyRepository.save(company);
        CustomUserDetails principal = userDetailsService.loadCompanyByEmail(company.getEmail());
        return issueTokenPair(principal);
    }

    // ── Login ────────────────────────────────────────────────────────────────

    @Transactional
    public AuthResponse loginCompany(LoginRequest req) {
        CustomUserDetails principal = userDetailsService.loadCompanyByEmail(req.getEmail());
        verifyPassword(req.getPassword(), principal.getPassword());
        return issueTokenPair(principal);
    }

    @Transactional
    public AuthResponse loginUser(LoginRequest req) {
        CustomUserDetails principal = userDetailsService.loadUserByEmail(req.getEmail());
        verifyPassword(req.getPassword(), principal.getPassword());
        return issueTokenPair(principal);
    }

    // ── Token refresh ("revive access") ──────────────────────────────────────

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest req) {
        RefreshToken stored = refreshTokenRepository.findByToken(req.getRefreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(stored);
            throw new BadRequestException("Refresh token expired – please log in again");
        }

        CustomUserDetails principal = stored.getPrincipalType() == RefreshToken.PrincipalType.COMPANY
                ? userDetailsService.loadCompanyByEmail(stored.getPrincipalEmail())
                : userDetailsService.loadUserByEmail(stored.getPrincipalEmail());

        // Rotate: delete old token, issue fresh pair
        refreshTokenRepository.delete(stored);
        return issueTokenPair(principal);
    }

    // ── Logout ───────────────────────────────────────────────────────────────

    @Transactional
    public void logout(RefreshTokenRequest req) {
        refreshTokenRepository.findByToken(req.getRefreshToken())
                .ifPresent(refreshTokenRepository::delete);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private AuthResponse issueTokenPair(CustomUserDetails principal) {
        String accessToken  = jwtTokenProvider.generateAccessToken(principal);
        String refreshValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshValue)
                .principalEmail(principal.getEmail())
                .principalType(RefreshToken.PrincipalType.valueOf(principal.getPrincipalType().name()))
                .principalId(principal.getPrincipalId())
                .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshValue)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .principalType(principal.getPrincipalType().name())
                .email(principal.getEmail())
                .build();
    }

    private void verifyPassword(String raw, String encoded) {
        if (!passwordEncoder.matches(raw, encoded)) {
            throw new BadCredentialsException("Invalid credentials");
        }
    }
}
