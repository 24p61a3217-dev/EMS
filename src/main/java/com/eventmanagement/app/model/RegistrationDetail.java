package com.eventmanagement.app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record RegistrationDetail(
        Long id,
        Long eventId,
        String eventTitle,
        LocalDate eventDate,
        LocalTime eventTime,
        String venue,
        Long studentId,
        String studentName,
        String studentEmail,
        String registrationCode,
        boolean checkedIn,
        LocalDateTime registeredAt,
        LocalDateTime attendedAt
) {
}
