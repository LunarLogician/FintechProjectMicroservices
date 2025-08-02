package com.fintech.authservice.dto;

import lombok.Data;

@Data
public class TokenValidationRequest {
    private String token;
    private String requestedUrl;
    private String httpMethod;
    private Integer requestedUserId; // For user-specific resource access
}
