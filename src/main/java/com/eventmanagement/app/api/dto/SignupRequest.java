package com.eventmanagement.app.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank @Size(min = 3, max = 120) String fullName,
        @Email @NotBlank String email,
        @NotBlank @Size(min = 6, max = 120) String password
) {
}
