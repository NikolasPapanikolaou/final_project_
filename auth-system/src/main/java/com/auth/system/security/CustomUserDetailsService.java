package com.auth.system.security;

import com.auth.system.entity.AppUser;
import com.auth.system.entity.Company;
import com.auth.system.repository.AppUserRepository;
import com.auth.system.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CompanyRepository companyRepository;
    private final AppUserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return companyRepository.findByEmail(email)
                .map(this::toCompanyDetails)
                .or(() -> userRepository.findByEmail(email).map(this::toUserDetails))
                .orElseThrow(() -> new UsernameNotFoundException("Principal not found: " + email));
    }

    @Transactional(readOnly = true)
    public CustomUserDetails loadCompanyByEmail(String email) {
        Company company = companyRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Company not found: " + email));
        return toCompanyDetails(company);
    }

    @Transactional(readOnly = true)
    public CustomUserDetails loadUserByEmail(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return toUserDetails(user);
    }

    private CustomUserDetails toCompanyDetails(Company company) {
        return new CustomUserDetails(
                company.getCompanyId(),
                company.getEmail(),
                company.getPassword(),
                CustomUserDetails.PrincipalType.COMPANY,
                company.getCompanyId()
        );
    }

    private CustomUserDetails toUserDetails(AppUser user) {
        return new CustomUserDetails(
                user.getUserId(),
                user.getEmail(),
                user.getPassword(),
                CustomUserDetails.PrincipalType.USER,
                user.getCompany().getCompanyId()
        );
    }
}
