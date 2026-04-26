package com.eventmanagement.app.repository;

import com.eventmanagement.app.model.MyRegistrationView;
import com.eventmanagement.app.model.RegistrationDetail;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class RegistrationRepository {

    private final JdbcTemplate jdbcTemplate;

    public RegistrationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(Long eventId, Long studentId, String registrationCode) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    """
                            INSERT INTO registrations (event_id, student_id, registration_code)
                            VALUES (?, ?, ?)
                            """,
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setLong(1, eventId);
            statement.setLong(2, studentId);
            statement.setString(3, registrationCode);
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public boolean existsByEventAndStudent(Long eventId, Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM registrations
                        WHERE event_id = ? AND student_id = ?
                        """,
                Integer.class,
                eventId,
                studentId
        );
        return count != null && count > 0;
    }

    public int countByEventId(Long eventId) {
        Integer count = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM registrations
                        WHERE event_id = ?
                        """,
                Integer.class,
                eventId
        );
        return count == null ? 0 : count;
    }

    public Optional<RegistrationDetail> findByCode(String registrationCode) {
        List<RegistrationDetail> registrations = jdbcTemplate.query(
                """
                        SELECT r.id,
                               r.event_id,
                               e.title AS event_title,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               r.student_id,
                               u.full_name AS student_name,
                               u.email AS student_email,
                               r.registration_code,
                               r.checked_in,
                               r.registered_at,
                               r.attended_at
                        FROM registrations r
                        INNER JOIN events e ON e.id = r.event_id
                        INNER JOIN users u ON u.id = r.student_id
                        WHERE r.registration_code = ?
                        """,
                registrationDetailRowMapper(),
                registrationCode
        );
        return registrations.stream().findFirst();
    }

    public List<RegistrationDetail> findByEventId(Long eventId) {
        return jdbcTemplate.query(
                """
                        SELECT r.id,
                               r.event_id,
                               e.title AS event_title,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               r.student_id,
                               u.full_name AS student_name,
                               u.email AS student_email,
                               r.registration_code,
                               r.checked_in,
                               r.registered_at,
                               r.attended_at
                        FROM registrations r
                        INNER JOIN events e ON e.id = r.event_id
                        INNER JOIN users u ON u.id = r.student_id
                        WHERE r.event_id = ?
                        ORDER BY r.registered_at DESC
                        """,
                registrationDetailRowMapper(),
                eventId
        );
    }

    public List<RegistrationDetail> findAllDetails() {
        return jdbcTemplate.query(
                """
                        SELECT r.id,
                               r.event_id,
                               e.title AS event_title,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               r.student_id,
                               u.full_name AS student_name,
                               u.email AS student_email,
                               r.registration_code,
                               r.checked_in,
                               r.registered_at,
                               r.attended_at
                        FROM registrations r
                        INNER JOIN events e ON e.id = r.event_id
                        INNER JOIN users u ON u.id = r.student_id
                        ORDER BY e.event_date ASC, e.event_time ASC, r.registered_at DESC
                        """,
                registrationDetailRowMapper()
        );
    }

    public List<MyRegistrationView> findByStudentId(Long studentId) {
        return jdbcTemplate.query(
                """
                        SELECT r.id AS registration_id,
                               r.event_id,
                               e.title AS event_title,
                               e.event_date,
                               e.event_time,
                               e.venue,
                               r.registration_code,
                               r.checked_in,
                               r.registered_at,
                               r.attended_at
                        FROM registrations r
                        INNER JOIN events e ON e.id = r.event_id
                        WHERE r.student_id = ?
                        ORDER BY e.event_date ASC, e.event_time ASC
                        """,
                (resultSet, rowNum) -> new MyRegistrationView(
                        resultSet.getLong("registration_id"),
                        resultSet.getLong("event_id"),
                        resultSet.getString("event_title"),
                        resultSet.getDate("event_date").toLocalDate(),
                        resultSet.getTime("event_time").toLocalTime(),
                        resultSet.getString("venue"),
                        resultSet.getString("registration_code"),
                        resultSet.getBoolean("checked_in"),
                        resultSet.getTimestamp("registered_at").toLocalDateTime(),
                        resultSet.getTimestamp("attended_at") == null ? null : resultSet.getTimestamp("attended_at").toLocalDateTime()
                ),
                studentId
        );
    }

    public int markCheckedIn(Long registrationId) {
        return jdbcTemplate.update(
                """
                        UPDATE registrations
                        SET checked_in = TRUE,
                            attended_at = CURRENT_TIMESTAMP
                        WHERE id = ? AND checked_in = FALSE
                        """,
                registrationId
        );
    }

    public int countAll() {
        Integer value = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM registrations", Integer.class);
        return value == null ? 0 : value;
    }

    public int countCheckedIn() {
        Integer value = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM registrations
                        WHERE checked_in = TRUE
                        """,
                Integer.class
        );
        return value == null ? 0 : value;
    }

    private org.springframework.jdbc.core.RowMapper<RegistrationDetail> registrationDetailRowMapper() {
        return (resultSet, rowNum) -> new RegistrationDetail(
                resultSet.getLong("id"),
                resultSet.getLong("event_id"),
                resultSet.getString("event_title"),
                resultSet.getDate("event_date").toLocalDate(),
                resultSet.getTime("event_time").toLocalTime(),
                resultSet.getString("venue"),
                resultSet.getLong("student_id"),
                resultSet.getString("student_name"),
                resultSet.getString("student_email"),
                resultSet.getString("registration_code"),
                resultSet.getBoolean("checked_in"),
                resultSet.getTimestamp("registered_at").toLocalDateTime(),
                resultSet.getTimestamp("attended_at") == null ? null : resultSet.getTimestamp("attended_at").toLocalDateTime()
        );
    }
}
