package com.eprocurement.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MfaVerificationRequest {
    @NotBlank(message = "MFA Code is required")
    private String code;

    private String tempToken; // Optional, depending on flow
}
