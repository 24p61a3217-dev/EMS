package com.eventmanagement.app.security;

import com.eventmanagement.app.model.Role;

public record AuthenticatedUser(
        Long id,
        String fullName,
        String email,
        Role role
) {
}
