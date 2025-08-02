package com.fintech.authservice.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.fintech.authservice.dto.LoginRequest;
import com.fintech.authservice.dto.PermissionCheckRequest;
import com.fintech.authservice.dto.SignupRequest;
import com.fintech.authservice.dto.TokenValidationResponse;
import com.fintech.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("v1/auth")
public class AuthController {

	private final AuthService authService;

	@PostMapping("/signup")
	public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
		return authService.signup(request);
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
		return authService.login(request);
	}

	@PostMapping("/refresh")
	public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authHeader) {
		String refreshToken = authHeader.substring(7);
		System.out.println("Received Refresh Token: " + refreshToken);
		return authService.refreshAccessToken(refreshToken);

	}

	@PostMapping("/validate-simple")
	public ResponseEntity<TokenValidationResponse> validateToken() {
		System.out.println("Validating token...");
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth == null || !auth.isAuthenticated()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new TokenValidationResponse(false, null, null));
		}

		String userId = auth.getName();
		String role = auth.getAuthorities().stream().findFirst()
				.map(grantedAuthority -> grantedAuthority.getAuthority().replace("ROLE_", "")).orElse(null);

		return ResponseEntity.ok(new TokenValidationResponse(true, Long.valueOf(userId), role));
	}

	@PostMapping("/validate-access")
	public ResponseEntity<?> validateAccess(@RequestHeader("Authorization") String authHeader,
			@RequestBody PermissionCheckRequest request) {

		String token = authHeader.substring(7);
		boolean isAllowed = authService.isAccessAllowed(token, request.getHttpMethod(), request.getUrl());

		return ResponseEntity.ok(Map.of("access", isAllowed));

	}

}