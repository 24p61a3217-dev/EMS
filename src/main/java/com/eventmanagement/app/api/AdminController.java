package com.eventmanagement.app.api;

import com.eventmanagement.app.api.dto.AdminDashboardResponse;
import com.eventmanagement.app.api.dto.EventRequest;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard(HttpServletRequest request) {
        return adminService.dashboard(currentUser(request));
    }

    @PostMapping("/events")
    public Map<String, Object> createEvent(@Valid @RequestBody EventRequest request, HttpServletRequest httpRequest) {
        Long eventId = adminService.createEvent(currentUser(httpRequest), request);
        return Map.of("message", "Event created successfully.", "eventId", eventId);
    }

    @PutMapping("/events/{eventId}")
    public Map<String, String> updateEvent(@PathVariable Long eventId, @Valid @RequestBody EventRequest request) {
        adminService.updateEvent(eventId, request);
        return Map.of("message", "Event updated successfully.");
    }

    @DeleteMapping("/events/{eventId}")
    public Map<String, String> deleteEvent(@PathVariable Long eventId) {
        adminService.deleteEvent(eventId);
        return Map.of("message", "Event deleted successfully.");
    }

    @GetMapping("/events/{eventId}/registrations")
    public Map<String, Object> eventRegistrations(@PathVariable Long eventId) {
        return Map.of("registrations", adminService.registrationsForEvent(eventId));
    }

    @GetMapping("/registrations/code/{code}")
    public Map<String, Object> findByCode(@PathVariable String code) {
        return Map.of("registration", adminService.findRegistrationByCode(code));
    }

    @PostMapping("/registrations/{registrationId}/check-in")
    public Map<String, String> checkIn(@PathVariable Long registrationId) {
        adminService.checkIn(registrationId);
        return Map.of("message", "Participant attendance marked successfully.");
    }

    @GetMapping("/reports/participants.csv")
    public ResponseEntity<byte[]> allParticipantsReport() {
        return csvResponse(
                adminService.buildParticipantReport(),
                "participants-" + nowStamp() + ".csv"
        );
    }

    @GetMapping("/reports/events/{eventId}.csv")
    public ResponseEntity<byte[]> eventParticipantsReport(@PathVariable Long eventId) {
        return csvResponse(
                adminService.buildParticipantReportForEvent(eventId),
                "event-" + eventId + "-participants-" + nowStamp() + ".csv"
        );
    }

    private AuthenticatedUser currentUser(HttpServletRequest request) {
        return (AuthenticatedUser) request.getAttribute("authenticatedUser");
    }

    private ResponseEntity<byte[]> csvResponse(byte[] content, String fileName) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(content);
    }

    private String nowStamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"));
    }
}
