package com.eventmanagement.app.api.dto;

import com.eventmanagement.app.model.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {
}
