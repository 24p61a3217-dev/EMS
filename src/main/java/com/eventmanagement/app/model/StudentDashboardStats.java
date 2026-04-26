package com.eventmanagement.app.model;

public record StudentDashboardStats(
        int availableEvents,
        int myRegistrations,
        int checkedInCount
) {
}
