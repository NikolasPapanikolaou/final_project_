package com.auth.system.repository;

import com.auth.system.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);
    List<AppUser> findAllByCompany_CompanyId(UUID companyId);
    Optional<AppUser> findByUserIdAndCompany_CompanyId(UUID userId, UUID companyId);
    boolean existsByEmail(String email);
}
