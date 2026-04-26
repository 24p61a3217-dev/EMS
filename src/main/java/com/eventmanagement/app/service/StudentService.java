package com.eventmanagement.app.service;

import com.eventmanagement.app.api.dto.StudentDashboardResponse;
import com.eventmanagement.app.api.dto.UserResponse;
import com.eventmanagement.app.model.Event;
import com.eventmanagement.app.model.MyRegistrationView;
import com.eventmanagement.app.model.StudentDashboardStats;
import com.eventmanagement.app.model.StudentEventView;
import com.eventmanagement.app.repository.EventRepository;
import com.eventmanagement.app.repository.RegistrationRepository;
import com.eventmanagement.app.security.AuthenticatedUser;
import com.eventmanagement.app.util.AppException;
import com.eventmanagement.app.util.CodeGenerator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public StudentService(EventRepository eventRepository, RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    public StudentDashboardResponse dashboard(AuthenticatedUser student) {
        List<StudentEventView> events = eventRepository.findAllForStudent(student.id());
        List<MyRegistrationView> myRegistrations = registrationRepository.findByStudentId(student.id());

        int checkedInCount = (int) myRegistrations.stream().filter(MyRegistrationView::checkedIn).count();
        int availableEvents = (int) events.stream()
                .filter(event -> "OPEN".equalsIgnoreCase(event.status()))
                .count();

        return new StudentDashboardResponse(
                new UserResponse(student.id(), student.fullName(), student.email(), student.role()),
                new StudentDashboardStats(availableEvents, myRegistrations.size(), checkedInCount),
                events,
                myRegistrations
        );
    }

    public Map<String, Object> register(AuthenticatedUser student, Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Event not found."));

        if (!"OPEN".equalsIgnoreCase(event.status())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "This event is not open for registrations.");
        }
        if (registrationRepository.existsByEventAndStudent(eventId, student.id())) {
            throw new AppException(HttpStatus.CONFLICT, "You are already registered for this event.");
        }

        if (event.capacity() != null) {
            int currentCount = registrationRepository.countByEventId(eventId);
            if (currentCount >= event.capacity()) {
                throw new AppException(HttpStatus.BAD_REQUEST, "This event has reached its registration limit.");
            }
        }

        String code = CodeGenerator.registrationCode();
        try {
            registrationRepository.create(eventId, student.id(), code);
        } catch (DataIntegrityViolationException exception) {
            throw new AppException(HttpStatus.CONFLICT, "Registration could not be completed. Please try again.");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Registration successful.");
        response.put("registrationCode", code);
        return response;
    }
}
