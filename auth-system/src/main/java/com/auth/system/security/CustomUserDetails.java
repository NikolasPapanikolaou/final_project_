package com.auth.system.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Getter
public class CustomUserDetails implements UserDetails {

    private final UUID principalId;
    private final String email;
    private final String password;
    private final PrincipalType principalType;
    private final UUID companyId;
    private final Collection<? extends GrantedAuthority> authorities;

    public enum PrincipalType {
        COMPANY, USER
    }

    public CustomUserDetails(UUID principalId, String email, String password,
                              PrincipalType principalType, UUID companyId) {
        this.principalId = principalId;
        this.email = email;
        this.password = password;
        this.principalType = principalType;
        this.companyId = companyId;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + principalType.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()               { return true; }
}
