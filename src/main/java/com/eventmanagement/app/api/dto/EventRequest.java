package com.eventmanagement.app.api.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 80) String category,
        @NotBlank @Size(max = 4000) String description,
        @NotNull @FutureOrPresent LocalDate eventDate,
        @NotNull LocalTime eventTime,
        @NotBlank @Size(max = 160) String venue,
        @NotBlank @Size(max = 120) String organizer,
        @Positive Integer capacity,
        @NotBlank @Size(max = 20) String status
) {
}
