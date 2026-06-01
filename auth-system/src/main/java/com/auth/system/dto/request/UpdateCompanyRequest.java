package com.auth.system.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateCompanyRequest {

    private String companyName;

    @Email(message = "Invalid email format")
    private String email;
}
