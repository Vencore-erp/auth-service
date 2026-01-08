package com.eprocurement.auth_service.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SecurityConfigDto {
    private int sessionTimeoutMinutes;
    private String mfaPolicy;
    private List<String> mfaAllowedMethods;
}
