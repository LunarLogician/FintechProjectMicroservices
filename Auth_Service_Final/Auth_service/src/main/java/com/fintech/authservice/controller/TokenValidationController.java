package com.fintech.authservice.controller;

import com.fintech.authservice.dto.TokenValidationRequest;
import com.fintech.authservice.dto.TokenValidationResponse;
import com.fintech.authservice.service.TokenValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class TokenValidationController {

    @Autowired
    private TokenValidationService tokenValidationService;

    @PostMapping("/validate-simple")
    public ResponseEntity<TokenValidationResponse> validateTokenSimple(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        
        System.out.println("🔍 TokenValidationController: Received validation request");
        System.out.println("📋 TokenValidationController: Token present: " + (token != null && !token.trim().isEmpty()));
        
        if (token == null || token.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                TokenValidationResponse.builder()
                    .valid(false)
                    .message("Token is required")
                    .build()
            );
        }

        TokenValidationResponse response = tokenValidationService.validateTokenOnly(token);
        System.out.println("✅ TokenValidationController: Validation complete - valid: " + response.isValid());
        return ResponseEntity.ok(response);
    }

  
}
