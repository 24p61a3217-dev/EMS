package com.eventmanagement.app.service;

import com.eventmanagement.app.api.dto.AdminDashboardResponse;
import com.eventmanagement.app.api.dto.EventRequest;
import com.eventmanagement.app.api.dto.UserResponse;
import com.eventmanagement.app.model.AdminDashboardStats;
import com.eventmanagement.app.model.Event;
import com.eventmanagement.app.model.RegistrationDetail;
import com.eventmanagement.app.repository.EventRepository;
import com.eventmanagement.app.repository.RegistrationRepository;
import com.eventmanagement.app.repository.UserRepository;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.util.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;

    public AdminService(
            EventRepository eventRepository,
            RegistrationRepository registrationRepository,
            UserRepository userRepository
    ) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
    }

    public AdminDashboardResponse dashboard(AuthenticatedUser admin) {
        List<RegistrationDetail> recentRegistrations = registrationRepository.findAllDetails().stream()
                .limit(6)
                .toList();

        return new AdminDashboardResponse(
                new UserResponse(admin.id(), admin.fullName(), admin.email(), admin.role()),
                new AdminDashboardStats(
                        eventRepository.countEvents(),
                        registrationRepository.countAll(),
                        registrationRepository.countCheckedIn(),
                        userRepository.countStudents()
                ),
                eventRepository.findAllSummaries(),
                recentRegistrations
        );
    }

    public Long createEvent(AuthenticatedUser admin, EventRequest request) {
        return eventRepository.create(request, admin.id());
    }

    public void updateEvent(Long eventId, EventRequest request) {
        ensureEventExists(eventId);
        eventRepository.update(eventId, request);
    }

    public void deleteEvent(Long eventId) {
        ensureEventExists(eventId);
        eventRepository.delete(eventId);
    }

    public List<RegistrationDetail> registrationsForEvent(Long eventId) {
        ensureEventExists(eventId);
        return registrationRepository.findByEventId(eventId);
    }

    public RegistrationDetail findRegistrationByCode(String code) {
        return registrationRepository.findByCode(code.trim().toUpperCase())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Registration code not found."));
    }

    public void checkIn(Long registrationId) {
        int updatedRows = registrationRepository.markCheckedIn(registrationId);
        if (updatedRows == 0) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Registration was not found or is already checked in.");
        }
    }

    public byte[] buildParticipantReport() {
        return buildCsv(registrationRepository.findAllDetails());
    }

    public byte[] buildParticipantReportForEvent(Long eventId) {
        ensureEventExists(eventId);
        return buildCsv(registrationRepository.findByEventId(eventId));
    }

    private Event ensureEventExists(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Event not found."));
    }

    private byte[] buildCsv(List<RegistrationDetail> registrations) {
        StringBuilder builder = new StringBuilder();
        builder.append("Event Title,Event Date,Event Time,Venue,Student Name,Student Email,Registration Code,Checked In,Registered At,Attended At\n");
        for (RegistrationDetail registration : registrations) {
            builder.append(csv(registration.eventTitle())).append(',')
                    .append(registration.eventDate()).append(',')
                    .append(registration.eventTime()).append(',')
                    .append(csv(registration.venue())).append(',')
                    .append(csv(registration.studentName())).append(',')
                    .append(csv(registration.studentEmail())).append(',')
                    .append(csv(registration.registrationCode())).append(',')
                    .append(registration.checkedIn()).append(',')
                    .append(registration.registeredAt()).append(',')
                    .append(registration.attendedAt() == null ? "" : registration.attendedAt())
                    .append('\n');
        }
        return builder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
