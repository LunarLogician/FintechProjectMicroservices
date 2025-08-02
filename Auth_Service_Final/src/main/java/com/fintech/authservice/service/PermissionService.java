package com.fintech.authservice.service;

import com.fintech.authservice.model.Permission;
import com.fintech.authservice.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionService {

	private final PermissionRepository permissionRepository;

	public boolean isAllowed(String method, String path, String role) {
		List<Permission> permissions = permissionRepository.findByMethod(method);

		String normalizedRequestPath = normalizePath(path);

		for (Permission permission : permissions) {
			String permissionPath = permission.getPath();
			if (pathsMatch(normalizedRequestPath, permissionPath)) {
				String[] allowedRoles = permission.getRoles().split(",");
				for (String allowedRole : allowedRoles) {
					if (allowedRole.trim().equalsIgnoreCase(role)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	private String normalizePath(String path) {
		return path.replaceAll("/\\d+", "/{id}");
	}

	private boolean pathsMatch(String requestPath, String permissionPath) {
		return requestPath.equalsIgnoreCase(permissionPath);
	}
}
