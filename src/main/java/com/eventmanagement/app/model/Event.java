package com.eventmanagement.app.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record Event(
        Long id,
        String title,
        String category,
        String description,
        LocalDate eventDate,
        LocalTime eventTime,
        String venue,
        String organizer,
        Integer capacity,
        String status,
        Long createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
