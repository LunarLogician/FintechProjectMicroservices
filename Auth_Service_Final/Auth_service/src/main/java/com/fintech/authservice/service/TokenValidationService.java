package com.fintech.authservice.service;

import com.fintech.authservice.dto.TokenValidationRequest;
import com.fintech.authservice.dto.TokenValidationResponse;
import com.fintech.authservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TokenValidationService {

    @Autowired
    private JwtUtil jwtUtil;

    // Define endpoint permissions
    private static final Map<String, List<String>> ENDPOINT_PERMISSIONS = new HashMap<>();

    static {
        // Card Service endpoints
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/cards", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/cards/*/verify/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("POST:/api/v1/cards", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/cards/*/block", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/cards/*/unblock", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/cards/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("POST:/api/v1/cards/internal/verify", Arrays.asList("ADMIN", "USER"));

        // Transaction Service endpoints
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/transactions", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("POST:/api/v1/transactions", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/transactions/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/transactions/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("DELETE:/api/v1/transactions/*", Arrays.asList("ADMIN"));

        // Account Service endpoints
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/accounts", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("POST:/api/v1/accounts", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/accounts/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/accounts/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("DELETE:/api/v1/accounts/*", Arrays.asList("ADMIN"));

        // Admin only endpoints
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/admin/*", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("POST:/api/v1/admin/*", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/admin/*", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("DELETE:/api/v1/admin/*", Arrays.asList("ADMIN"));

        // User management endpoints
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/users", Arrays.asList("ADMIN"));
        ENDPOINT_PERMISSIONS.put("GET:/api/v1/users/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("PUT:/api/v1/users/*", Arrays.asList("ADMIN", "USER"));
        ENDPOINT_PERMISSIONS.put("DELETE:/api/v1/users/*", Arrays.asList("ADMIN"));
    }

  public TokenValidationResponse validateTokenOnly(String token) {
    try {
        System.out.println("🔍 Auth Service: Validating token...");
        
        // First check if token is valid (signature and expiration)
        if (!jwtUtil.validateToken(token)) {
            System.out.println("❌ Auth Service: Token validation failed");
            return TokenValidationResponse.builder()
                    .valid(false)
                    .message("Invalid or expired token")
                    .build();
        }

        // Check if it's an ACCESS token (not REFRESH)
        if (!jwtUtil.isAccessToken(token)) {
            System.out.println("❌ Auth Service: Refresh token used instead of access token");
            return TokenValidationResponse.builder()
                    .valid(false)
                    .message("Refresh token cannot be used for API access. Use access token instead.")
                    .build();
        }

        // Extract using correct field names
        String username = jwtUtil.getClaimFromToken(token, claims -> claims.get("sub", String.class));
        String role = jwtUtil.getClaimFromToken(token, claims -> claims.get("role", String.class));
        Integer userId = jwtUtil.getClaimFromToken(token, claims -> claims.get("id", Integer.class));
        
        System.out.println("✅ Auth Service: Valid ACCESS token - userId: " + userId + ", role: " + role + ", username: " + username);

        return TokenValidationResponse.builder()
                .valid(true)
                .message("Token is valid")
                .userId(userId)
                .role(role)
                .username(username)
                .hasPermission(true)
                .permissionMessage("Token validation only - no permission check")
                .build();

    } catch (Exception e) {
        System.out.println("❌ Auth Service: Exception during validation: " + e.getMessage());
        return TokenValidationResponse.builder()
                .valid(false)
                .message("Token validation failed: " + e.getMessage())
                .build();
    }
}
   

    private boolean checkEndpointPermission(TokenValidationRequest request, String userRole, Integer tokenUserId) {
        String endpointKey = request.getHttpMethod() + ":" + request.getRequestedUrl();
        
        // Normalize the endpoint key to handle path variables
        endpointKey = normalizeEndpoint(endpointKey);
        
        List<String> allowedRoles = ENDPOINT_PERMISSIONS.get(endpointKey);
        
        if (allowedRoles == null) {
            // If endpoint not found in permissions, check if it's a wildcard match
            for (String key : ENDPOINT_PERMISSIONS.keySet()) {
                if (matchesWildcard(endpointKey, key)) {
                    allowedRoles = ENDPOINT_PERMISSIONS.get(key);
                    break;
                }
            }
            
            if (allowedRoles == null) {
                // If still not found, allow access (or you can deny by default)
                return true;
            }
        }

        // Check if user's role is allowed
        if (!allowedRoles.contains(userRole)) {
            return false;
        }

        // Additional check for user-specific resources
        if ("USER".equals(userRole) && request.getRequestedUserId() != null) {
            return tokenUserId.equals(request.getRequestedUserId());
        }

        return true;
    }

    private String normalizeEndpoint(String endpoint) {
        // Replace path variables with wildcards for matching
        // Example: GET:/api/v1/cards/123/verify/456 -> GET:/api/v1/cards/*/verify/*
        return endpoint.replaceAll("/\\d+", "/*");
    }

    private boolean matchesWildcard(String endpoint, String pattern) {
        // Convert pattern to regex and check if endpoint matches
        String regex = pattern.replace("/*", "/[^/]*");
        return endpoint.matches(regex);
    }

    // Method to add or update endpoint permissions dynamically
    public void addEndpointPermission(String httpMethod, String url, List<String> roles) {
        String key = httpMethod + ":" + url;
        ENDPOINT_PERMISSIONS.put(key, roles);
    }

    // Method to get all endpoint permissions (for debugging/management)
    public Map<String, List<String>> getAllEndpointPermissions() {
        return new HashMap<>(ENDPOINT_PERMISSIONS);
    }
}
