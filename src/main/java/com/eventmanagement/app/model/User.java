package com.eventmanagement.app.model;

import java.time.LocalDateTime;

public record User(
        Long id,
        String fullName,
        String email,
        String passwordHash,
        Role role,
        LocalDateTime createdAt
) {
}
