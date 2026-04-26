package com.eventmanagement.app.service;

import com.eventmanagement.app.api.dto.AuthResponse;
import com.eventmanagement.app.api.dto.LoginRequest;
import com.eventmanagement.app.api.dto.SignupRequest;
import com.eventmanagement.app.api.dto.UserResponse;
import com.eventmanagement.app.model.Role;
import com.eventmanagement.app.model.User;
import com.eventmanagement.app.repository.UserRepository;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.security.JwtService;
import com.eventmanagement.app.security.PasswordService;
import com.eventmanagement.app.util.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordService passwordService, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        Role expectedRole = parseRole(request.expectedRole());
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (!passwordService.matches(request.password(), user.passwordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        if (user.role() != expectedRole) {
            throw new AppException(HttpStatus.FORBIDDEN, "Please log in through the correct role panel.");
        }

        return new AuthResponse(jwtService.generateToken(user), toUserResponse(user));
    }

    public AuthResponse signup(SignupRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        userRepository.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new AppException(HttpStatus.CONFLICT, "An account with this email already exists.");
        });

        String passwordHash = passwordService.hash(request.password());
        Long userId = userRepository.createUser(request.fullName().trim(), normalizedEmail, passwordHash, Role.STUDENT);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to create account."));
        return new AuthResponse(jwtService.generateToken(user), toUserResponse(user));
    }

    public UserResponse me(AuthenticatedUser authenticatedUser) {
        return new UserResponse(
                authenticatedUser.id(),
                authenticatedUser.fullName(),
                authenticatedUser.email(),
                authenticatedUser.role()
        );
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(user.id(), user.fullName(), user.email(), user.role());
    }

    private Role parseRole(String role) {
        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (Exception exception) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Unsupported role selected.");
        }
    }
}
