package com.eventmanagement.app.api.dto;

import com.eventmanagement.app.model.MyRegistrationView;
import com.eventmanagement.app.model.StudentDashboardStats;
import com.eventmanagement.app.model.StudentEventView;

import java.util.List;

public record StudentDashboardResponse(
        UserResponse user,
        StudentDashboardStats stats,
        List<StudentEventView> events,
        List<MyRegistrationView> myRegistrations
) {
}
