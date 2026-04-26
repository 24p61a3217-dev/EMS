package com.eventmanagement.app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record MyRegistrationView(
        Long registrationId,
        Long eventId,
        String eventTitle,
        LocalDate eventDate,
        LocalTime eventTime,
        String venue,
        String registrationCode,
        boolean checkedIn,
        LocalDateTime registeredAt,
        LocalDateTime attendedAt
) {
}
