package com.auth.system.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private String principalEmail;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PrincipalType principalType;

    @Column(nullable = false)
    private UUID principalId;

    @Column(nullable = false)
    private Instant expiresAt;

    public enum PrincipalType {
        COMPANY, USER
    }
}
