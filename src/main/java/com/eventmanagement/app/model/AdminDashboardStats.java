package com.eventmanagement.app.model;

public record AdminDashboardStats(
        int totalEvents,
        int totalRegistrations,
        int checkedInCount,
        int totalStudents
) {
}
