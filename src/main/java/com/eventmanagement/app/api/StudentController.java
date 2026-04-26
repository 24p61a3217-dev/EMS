package com.eventmanagement.app.api;

import com.eventmanagement.app.api.dto.StudentDashboardResponse;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public StudentDashboardResponse dashboard(HttpServletRequest request) {
        return studentService.dashboard(currentUser(request));
    }

    @PostMapping("/events/{eventId}/register")
    public Map<String, Object> register(@PathVariable Long eventId, HttpServletRequest request) {
        return studentService.register(currentUser(request), eventId);
    }

    private AuthenticatedUser currentUser(HttpServletRequest request) {
        return (AuthenticatedUser) request.getAttribute("authenticatedUser");
    }
}
