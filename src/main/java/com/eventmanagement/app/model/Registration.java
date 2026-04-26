package com.eventmanagement.app.model;

import java.time.LocalDateTime;

public record Registration(
        Long id,
        Long eventId,
        Long studentId,
        String registrationCode,
        boolean checkedIn,
        LocalDateTime registeredAt,
        LocalDateTime attendedAt
) {
}
