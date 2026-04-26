package com.eventmanagement.app.repository;

import com.eventmanagement.app.api.dto.EventRequest;
import com.eventmanagement.app.model.Event;
import com.eventmanagement.app.model.EventSummary;
import com.eventmanagement.app.model.StudentEventView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class EventRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Event> eventRowMapper = (resultSet, rowNum) -> new Event(
            resultSet.getLong("id"),
            resultSet.getString("title"),
            resultSet.getString("category"),
            resultSet.getString("description"),
            resultSet.getDate("event_date").toLocalDate(),
            resultSet.getTime("event_time").toLocalTime(),
            resultSet.getString("venue"),
            resultSet.getString("organizer"),
            (Integer) resultSet.getObject("capacity"),
            resultSet.getString("status"),
            resultSet.getLong("created_by"),
            resultSet.getTimestamp("created_at").toLocalDateTime(),
            resultSet.getTimestamp("updated_at").toLocalDateTime()
    );

    public EventRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(EventRequest request, Long adminId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    """
                            INSERT INTO events (title, category, description, event_date, event_time, venue, organizer, capacity, status, created_by)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """,
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, request.title());
            statement.setString(2, request.category());
            statement.setString(3, request.description());
            statement.setObject(4, request.eventDate());
            statement.setObject(5, request.eventTime());
            statement.setString(6, request.venue());
            statement.setString(7, request.organizer());
            statement.setObject(8, request.capacity());
            statement.setString(9, request.status());
            statement.setLong(10, adminId);
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(Long eventId, EventRequest request) {
        jdbcTemplate.update(
                """
                        UPDATE events
                        SET title = ?, category = ?, description = ?, event_date = ?, event_time = ?,
                            venue = ?, organizer = ?, capacity = ?, status = ?
                        WHERE id = ?
                        """,
                request.title(),
                request.category(),
                request.description(),
                request.eventDate(),
                request.eventTime(),
                request.venue(),
                request.organizer(),
                request.capacity(),
                request.status(),
                eventId
        );
    }

    public void delete(Long eventId) {
        jdbcTemplate.update("DELETE FROM events WHERE id = ?", eventId);
    }

    public Optional<Event> findById(Long eventId) {
        List<Event> events = jdbcTemplate.query(
                """
                        SELECT id, title, category, description, event_date, event_time, venue, organizer, capacity, status, created_by, created_at, updated_at
                        FROM events
                        WHERE id = ?
                        """,
                eventRowMapper,
                eventId
        );
        return events.stream().findFirst();
    }

    public List<EventSummary> findAllSummaries() {
        return jdbcTemplate.query(
                """
                        SELECT e.id,
                               e.title,
                               e.category,
                               e.description,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               e.organizer,
                               e.capacity,
                               e.status,
                               COUNT(r.id) AS registration_count,
                               COALESCE(SUM(CASE WHEN r.checked_in = TRUE THEN 1 ELSE 0 END), 0) AS checked_in_count
                        FROM events e
                        LEFT JOIN registrations r ON r.event_id = e.id
                        GROUP BY e.id, e.title, e.category, e.description, e.event_date, e.event_time, e.venue,
                                 e.organizer, e.capacity, e.status
                        ORDER BY e.event_date ASC, e.event_time ASC
                        """,
                (resultSet, rowNum) -> {
                    Integer capacity = (Integer) resultSet.getObject("capacity");
                    int registrationCount = resultSet.getInt("registration_count");
                    Integer remainingSeats = capacity == null ? null : Math.max(capacity - registrationCount, 0);
                    return new EventSummary(
                            resultSet.getLong("id"),
                            resultSet.getString("title"),
                            resultSet.getString("category"),
                            resultSet.getString("description"),
                            resultSet.getDate("event_date").toLocalDate(),
                            resultSet.getTime("event_time").toLocalTime(),
                            resultSet.getString("venue"),
                            resultSet.getString("organizer"),
                            capacity,
                            resultSet.getString("status"),
                            registrationCount,
                            resultSet.getInt("checked_in_count"),
                            remainingSeats
                    );
                }
        );
    }

    public List<StudentEventView> findAllForStudent(Long studentId) {
        return jdbcTemplate.query(
                """
                        SELECT e.id,
                               e.title,
                               e.category,
                               e.description,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               e.organizer,
                               e.capacity,
                               e.status,
                               COUNT(r_all.id) AS registration_count,
                               MAX(CASE WHEN r_student.id IS NOT NULL THEN 1 ELSE 0 END) AS already_registered,
                               MAX(r_student.registration_code) AS registration_code,
                               MAX(CASE WHEN r_student.checked_in = TRUE THEN 1 ELSE 0 END) AS checked_in
                        FROM events e
                        LEFT JOIN registrations r_all ON r_all.event_id = e.id
                        LEFT JOIN registrations r_student ON r_student.event_id = e.id AND r_student.student_id = ?
                        GROUP BY e.id, e.title, e.category, e.description, e.event_date, e.event_time, e.venue,
                                 e.organizer, e.capacity, e.status
                        ORDER BY e.event_date ASC, e.event_time ASC
                        """,
                (resultSet, rowNum) -> new StudentEventView(
                        resultSet.getLong("id"),
                        resultSet.getString("title"),
                        resultSet.getString("category"),
                        resultSet.getString("description"),
                        resultSet.getDate("event_date").toLocalDate(),
                        resultSet.getTime("event_time").toLocalTime(),
                        resultSet.getString("venue"),
                        resultSet.getString("organizer"),
                        (Integer) resultSet.getObject("capacity"),
                        resultSet.getString("status"),
                        resultSet.getInt("registration_count"),
                        resultSet.getInt("already_registered") == 1,
                        resultSet.getString("registration_code"),
                        resultSet.getInt("checked_in") == 1
                ),
                studentId
        );
    }

    public int countEvents() {
        Integer value = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM events", Integer.class);
        return value == null ? 0 : value;
    }
}
