package com.fintech.authservice.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fintech.authservice.dto.UserCreationRequest;
import com.fintech.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("v1/auth")

public class UserController {
	private final AuthService authService;

	@GetMapping("/users")
	public ResponseEntity<?> users(Pageable pageable) {
		return authService.viewUsers(pageable);
	}

	@PostMapping("/users")
	public ResponseEntity<?> createUsers(@Valid @RequestBody UserCreationRequest request,
			Authentication authentication) {
		return authService.createUsers(authentication, request);

	}

	@GetMapping("/users/{id}")
	public ResponseEntity<?> getUserById(@PathVariable Long id, Authentication authentication) {
		return authService.getUserById(id, authentication);
	}

}
