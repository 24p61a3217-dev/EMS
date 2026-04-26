package com.eventmanagement.app.config;

import com.eventmanagement.app.repository.UserRepository;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.security.JwtService;
import com.eventmanagement.app.util.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }
        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/signup") || path.startsWith("/api/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Missing or invalid authorization token.");
            return;
        }

        String token = authorization.substring(7);
        AuthenticatedUser authenticatedUser = jwtService.parseToken(token)
                .filter(user -> userRepository.findById(user.id()).isPresent())
                .orElse(null);

        if (authenticatedUser == null) {
            writeError(response, HttpStatus.UNAUTHORIZED, "Your session is invalid or expired. Please log in again.");
            return;
        }

        if (path.startsWith("/api/admin") && authenticatedUser.role() != com.eventmanagement.app.model.Role.ADMIN) {
            writeError(response, HttpStatus.FORBIDDEN, "Admin access is required.");
            return;
        }
        if (path.startsWith("/api/student") && authenticatedUser.role() != com.eventmanagement.app.model.Role.STUDENT) {
            writeError(response, HttpStatus.FORBIDDEN, "Student access is required.");
            return;
        }

        request.setAttribute("authenticatedUser", authenticatedUser);
        filterChain.doFilter(request, response);
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                Map.of()
        ));
    }
}
