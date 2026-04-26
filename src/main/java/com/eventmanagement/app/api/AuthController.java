package com.eventmanagement.app.api;

import com.eventmanagement.app.api.dto.AuthResponse;
import com.eventmanagement.app.api.dto.LoginRequest;
import com.eventmanagement.app.api.dto.SignupRequest;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest request) {
        return authService.signup(request);
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) request.getAttribute("authenticatedUser");
        return Map.of("user", authService.me(authenticatedUser));
    }
}
