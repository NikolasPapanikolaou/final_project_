package com.auth.system.service;

import com.auth.system.dto.request.UpdateCompanyRequest;
import com.auth.system.dto.response.CompanyResponse;
import com.auth.system.entity.Company;
import com.auth.system.entity.RefreshToken;
import com.auth.system.exception.BadRequestException;
import com.auth.system.exception.ResourceNotFoundException;
import com.auth.system.repository.CompanyRepository;
import com.auth.system.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional(readOnly = true)
    public CompanyResponse getCompany(UUID companyId) {
        return toResponse(findOrThrow(companyId));
    }

    @Transactional
    public CompanyResponse updateCompany(UUID companyId, UpdateCompanyRequest req) {
        Company company = findOrThrow(companyId);

        if (req.getCompanyName() != null) {
            company.setCompanyName(req.getCompanyName());
        }
        if (req.getEmail() != null && !req.getEmail().equals(company.getEmail())) {
            if (companyRepository.existsByEmail(req.getEmail())) {
                throw new BadRequestException("Email already in use");
            }
            company.setEmail(req.getEmail());
        }

        return toResponse(companyRepository.save(company));
    }

    @Transactional
    public void deleteCompany(UUID companyId) {
        Company company = findOrThrow(companyId);
        // Revoke all active refresh tokens for this company
        refreshTokenRepository.deleteByPrincipalEmailAndType(
                company.getEmail(), RefreshToken.PrincipalType.COMPANY);
        // Cascades delete all owned users + their data via Company.users
        companyRepository.delete(company);
    }

    private Company findOrThrow(UUID id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
    }

    private CompanyResponse toResponse(Company c) {
        return CompanyResponse.builder()
                .companyId(c.getCompanyId())
                .companyName(c.getCompanyName())
                .email(c.getEmail())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
