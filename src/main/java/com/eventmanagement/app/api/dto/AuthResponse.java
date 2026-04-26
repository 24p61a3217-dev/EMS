package com.eventmanagement.app.api.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
