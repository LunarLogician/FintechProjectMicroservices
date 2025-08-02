package com.fintech.authservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.fintech.authservice.dto.AccessValidationResponse;
import com.fintech.authservice.dto.LoginRequest;
import com.fintech.authservice.dto.LogoutRequest;
import com.fintech.authservice.dto.PermissionCheckRequest;
import com.fintech.authservice.dto.SignupRequest;
import com.fintech.authservice.dto.TokenValidationResponse;
import com.fintech.authservice.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.fintech.authservice.service.JwtService;

@RequiredArgsConstructor
@RestController
@RequestMapping("v1/auth")
public class AuthController {
   private final AuthService authService;
   private final JwtService jwtService;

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
		return authService.refreshAccessToken(refreshToken);

	}

	@PostMapping("/validate-simple")
	public ResponseEntity<TokenValidationResponse> validateToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			TokenValidationResponse resp = new TokenValidationResponse();
			resp.setValid(false);
			resp.setMessage("User is not authenticated");
			resp.setRole(null);
			resp.setUserId(null);
			resp.setUsername(null);
			resp.setHasPermission(false);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resp);
		}
		String token = authHeader.substring(7);
		try {
			if (!jwtService.validateToken(token)) {
				TokenValidationResponse resp = new TokenValidationResponse();
				resp.setValid(false);
				resp.setMessage("Invalid or expired token");
				resp.setRole(null);
				resp.setUserId(null);
				resp.setUsername(null);
				resp.setHasPermission(false);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resp);
			}
			String role = jwtService.extractRole(token);
			Long userId = jwtService.extractUserId(token);
			String username = jwtService.extractUsername(token);
			TokenValidationResponse resp = new TokenValidationResponse();
			resp.setValid(true);
			resp.setMessage("Token is valid");
			resp.setRole(role);
			resp.setUserId(userId);
			resp.setUsername(username);
			resp.setHasPermission(true); // Set your logic here
			return ResponseEntity.ok(resp);
		} catch (Exception e) {
			TokenValidationResponse resp = new TokenValidationResponse();
			resp.setValid(false);
			resp.setMessage("Invalid or expired token");
			resp.setRole(null);
			resp.setUserId(null);
			resp.setUsername(null);
			resp.setHasPermission(false);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resp);
		}
	}

	@PostMapping("/validate-access")
	public ResponseEntity<?> validateAccess(@RequestHeader("Authorization") String authHeader,
			@RequestBody PermissionCheckRequest request) {

		String token = authHeader.substring(7);
		boolean isAllowed = authService.isAccessAllowed(token, request.getHttpMethod(), request.getUrl());

		return ResponseEntity.ok(new AccessValidationResponse(isAllowed));

	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader,
			@RequestBody LogoutRequest request) {
		String accessToken = authHeader.replace("Bearer ", "");
		String refreshToken = request.getRefreshToken();

		return authService.logout(accessToken, refreshToken);
	}
}