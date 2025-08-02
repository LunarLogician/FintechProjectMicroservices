package com.fintech.authservice.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class TokenValidationResponse {
    private boolean valid;
    private String message;
    private Integer userId;
    private String role;
    private String username;
    private boolean hasPermission;
    private String permissionMessage;
}
