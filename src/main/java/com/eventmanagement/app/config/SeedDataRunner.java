package com.eventmanagement.app.config;

import com.eventmanagement.app.api.dto.EventRequest;
import com.eventmanagement.app.model.Role;
import com.eventmanagement.app.repository.EventRepository;
import com.eventmanagement.app.repository.UserRepository;
import com.eventmanagement.app.security.PasswordService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class SeedDataRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PasswordService passwordService;

    public SeedDataRunner(UserRepository userRepository, EventRepository eventRepository, PasswordService passwordService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.passwordService = passwordService;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long adminId = userRepository.findByEmail("admin@campus.local")
                .map(user -> user.id())
                .orElseGet(() -> userRepository.createUser(
                        "Event Admin",
                        "admin@campus.local",
                        passwordService.hash("admin123"),
                        Role.ADMIN
                ));

        userRepository.findByEmail("student@campus.local")
                .orElseGet(() -> {
                    Long studentId = userRepository.createUser(
                            "Demo Student",
                            "student@campus.local",
                            passwordService.hash("student123"),
                            Role.STUDENT
                    );
                    return userRepository.findById(studentId).orElseThrow();
                });

        if (eventRepository.countEvents() == 0) {
            eventRepository.create(
                    new EventRequest(
                            "Innovation Bootcamp",
                            "Workshop",
                            "A hands-on bootcamp for students to pitch ideas, build prototypes, and present to mentors.",
                            LocalDate.now().plusDays(7),
                            LocalTime.of(10, 30),
                            "Main Seminar Hall",
                            "CSI Student Club",
                            150,
                            "OPEN"
                    ),
                    adminId
            );
            eventRepository.create(
                    new EventRequest(
                            "Hackathon Kickoff",
                            "Competition",
                            "Launch event for the campus hackathon with rules, team formation, and mentor matching.",
                            LocalDate.now().plusDays(12),
                            LocalTime.of(9, 0),
                            "Auditorium",
                            "Tech Council",
                            200,
                            "OPEN"
                    ),
                    adminId
            );
        }
    }
}
