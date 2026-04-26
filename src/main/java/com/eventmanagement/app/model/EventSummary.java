package com.eventmanagement.app.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventSummary(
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
        int registrationCount,
        int checkedInCount,
        Integer remainingSeats
) {
}
