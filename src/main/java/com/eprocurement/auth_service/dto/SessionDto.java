package com.eprocurement.auth_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SessionDto {
    private String sessionId;
    private String userId;
    private String username;
    private String ipAddress;
    private LocalDateTime loginTime;
    private LocalDateTime lastActivity;
}
