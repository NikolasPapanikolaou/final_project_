package com.auth.system.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    public String generateAccessToken(CustomUserDetails principal) {
        return Jwts.builder()
                .subject(principal.getEmail())
                .claim("type", principal.getPrincipalType().name())
                .claim("principalId", principal.getPrincipalId().toString())
                .claim("companyId", principal.getCompanyId().toString())
                .claim("role", "ROLE_" + principal.getPrincipalType().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(signingKey())
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Invalid JWT: {}", e.getMessage());
            return false;
        }
    }

    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    public String getPrincipalTypeFromToken(String token) {
        return parseClaims(token).get("type", String.class);
    }

    public UUID getPrincipalIdFromToken(String token) {
        return UUID.fromString(parseClaims(token).get("principalId", String.class));
    }

    public UUID getCompanyIdFromToken(String token) {
        return UUID.fromString(parseClaims(token).get("companyId", String.class));
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey signingKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
