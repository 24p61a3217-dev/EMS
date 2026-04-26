package com.eventmanagement.app.api.dto;

import com.eventmanagement.app.model.AdminDashboardStats;
import com.eventmanagement.app.model.EventSummary;
import com.eventmanagement.app.model.RegistrationDetail;

import java.util.List;

public record AdminDashboardResponse(
        UserResponse user,
        AdminDashboardStats stats,
        List<EventSummary> events,
        List<RegistrationDetail> recentRegistrations
) {
}
