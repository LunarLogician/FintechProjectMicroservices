package com.fintech.authservice.dto;

public class TokenValidationResponse {
	private boolean valid;
	private String message;
	private String role;
	private Long userId;
	private String username;
	private boolean hasPermission;

	public TokenValidationResponse() {}

	public TokenValidationResponse(boolean valid, String message, String role, Long userId, String username, boolean hasPermission) {
		this.valid = valid;
		this.message = message;
		this.role = role;
		this.userId = userId;
		this.username = username;
		this.hasPermission = hasPermission;
	}

	public boolean isValid() {
		return valid;
	}

	public void setValid(boolean valid) {
		this.valid = valid;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public boolean isHasPermission() {
		return hasPermission;
	}

	public void setHasPermission(boolean hasPermission) {
		this.hasPermission = hasPermission;
	}
}
