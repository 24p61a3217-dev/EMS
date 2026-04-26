package com.eventmanagement.app.repository;

import com.eventmanagement.app.model.Role;
import com.eventmanagement.app.model.User;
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
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (resultSet, rowNum) -> new User(
            resultSet.getLong("id"),
            resultSet.getString("full_name"),
            resultSet.getString("email"),
            resultSet.getString("password_hash"),
            Role.valueOf(resultSet.getString("role")),
            resultSet.getTimestamp("created_at").toLocalDateTime()
    );

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByEmail(String email) {
        List<User> users = jdbcTemplate.query(
                """
                        SELECT id, full_name, email, password_hash, role, created_at
                        FROM users
                        WHERE email = ?
                        """,
                userRowMapper,
                email
        );
        return users.stream().findFirst();
    }

    public Optional<User> findById(Long id) {
        List<User> users = jdbcTemplate.query(
                """
                        SELECT id, full_name, email, password_hash, role, created_at
                        FROM users
                        WHERE id = ?
                        """,
                userRowMapper,
                id
        );
        return users.stream().findFirst();
    }

    public Long createUser(String fullName, String email, String passwordHash, Role role) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    """
                            INSERT INTO users (full_name, email, password_hash, role)
                            VALUES (?, ?, ?, ?)
                            """,
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setString(4, role.name());
            return statement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int countStudents() {
        Integer value = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM users
                        WHERE role = 'STUDENT'
                        """,
                Integer.class
        );
        return value == null ? 0 : value;
    }
}
