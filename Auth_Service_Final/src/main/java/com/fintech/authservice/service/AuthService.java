package com.fintech.authservice.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fintech.authservice.dto.LoginRequest;
import com.fintech.authservice.dto.SignupRequest;
import com.fintech.authservice.dto.UserCreationRequest;
import com.fintech.authservice.dto.UserResponse;
import com.fintech.authservice.exception.InvalidCredentialsException;
import com.fintech.authservice.exception.ResourceAlreadyExistsException;
import com.fintech.authservice.exception.ResourceNotFoundException;
import com.fintech.authservice.model.Role;
import com.fintech.authservice.model.User;
import com.fintech.authservice.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import static com.fintech.authservice.util.NameHelper.buildFullName;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final ModelMapper modelMapper;
	private final PermissionService permissionService;

	public ResponseEntity<?> signup(SignupRequest request) {
		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			throw new ResourceAlreadyExistsException("Email already exists");
		}
		if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
			throw new ResourceAlreadyExistsException("Phone number already exists");
		}

		User user = modelMapper.map(request, User.class);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole(Role.USER);

		userRepository.save(user);

		String fullName = buildFullName(user.getFirstName(), user.getLastName());
		return ResponseEntity.ok(Map.of("message", "Account created successfully", "Data",
				new UserResponse(user.getId(), fullName, user.getEmail(), user.getPhoneNumber())));
	}

	public ResponseEntity<?> login(LoginRequest request) {
		log.info("Attempting login for email: {}", request.getEmail());

		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> {
					log.warn("Login failed: User not found for email: {}", request.getEmail());
					return new ResourceNotFoundException("User not found");
				});

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			log.warn("Login failed: Invalid password for email: {}", request.getEmail());
			throw new InvalidCredentialsException("Password is not correct");
		}

		String accessToken = jwtService.generateToken(user.getId(), user.getRole());
		String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getRole());
		Date expiration = jwtService.extractExpiration(accessToken);

		String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(expiration);

		log.info("Login successful for email: {}. AccessToken expires at: {}", request.getEmail(), formattedDate);

		return ResponseEntity.ok(Map.of("message", "Login successful", "accessToken", accessToken, "refreshToken",
				refreshToken, "expiresAt", formattedDate));
	}

	private User getAuthenticatedUser() {
		Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
	}

	private void checkAdmin(User user) {
		if (user == null || user.getRole() != Role.ADMIN) {
			throw new AccessDeniedException("Access denied");
		}
	}

	public ResponseEntity<?> viewUsers(Pageable pageable) {
		User currentUser = getAuthenticatedUser();
		checkAdmin(currentUser);

		Page<User> userPage = userRepository.findAll(pageable);
		List<UserResponse> users = userPage.getContent().stream().map(u -> new UserResponse(u.getId(),
				buildFullName(u.getFirstName(), u.getLastName()), u.getEmail(), u.getPhoneNumber())).toList();

		return ResponseEntity.ok(Map.of("Data", users, "pageInfo",
				Map.of("currentPage", userPage.getNumber(), "totalPages", userPage.getTotalPages())));

	}

	public ResponseEntity<?> createUsers(Authentication authentication, UserCreationRequest request) {
		Long adminUserId = (Long) authentication.getPrincipal();
		User currentUser = userRepository.findById(adminUserId)
				.orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

		checkAdmin(currentUser);

		if (userRepository.findByEmail(request.getEmail()).isPresent()) {
			throw new ResourceAlreadyExistsException("Email already exists");
		}
		if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
			throw new ResourceAlreadyExistsException("Phone number already exists");
		}

		User user = modelMapper.map(request, User.class);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		userRepository.save(user);

		return ResponseEntity.ok(Map.of("message", user.getRole() + " created successfully", "user",
				new UserResponse(user.getId(), buildFullName(user.getFirstName(), user.getLastName()), user.getEmail(),
						user.getPhoneNumber())));
	}

	public ResponseEntity<?> refreshAccessToken(String refreshToken) {
		if (!jwtService.isRefreshToken(refreshToken)) {
			throw new AccessDeniedException("Invalid refresh token");
		}

		Long userId = jwtService.extractUserId(refreshToken);
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));

		String newAccessToken = jwtService.generateToken(user.getId(), user.getRole());
		return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
	}

	public ResponseEntity<?> getUserById(Long id, Authentication authentication) {
		Optional<User> userOptional = userRepository.findById(id);
		if (userOptional.isEmpty()) {
			throw new ResourceNotFoundException("User not found");
		}

		Object principal = authentication.getPrincipal();
		User targetUser = userOptional.get();

		if (principal instanceof Long userId) {
			boolean isAdmin = authentication.getAuthorities().stream()
					.anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

			if (userId.equals(id) || isAdmin) {
				return ResponseEntity.ok(targetUser);
			}
		}

		throw new AccessDeniedException("Access denied");
	}

	public boolean isAccessAllowed(String token, String method, String path) {
		String role = jwtService.extractRole(token);
		System.out.println("Checking access for role=" + role + " to method=" + method + " path=" + path);
		return permissionService.isAllowed(method, path, role);
	}

}
