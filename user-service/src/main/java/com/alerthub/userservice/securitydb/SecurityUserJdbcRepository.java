package com.alerthub.userservice.securitydb;

import com.alerthub.userservice.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SecurityUserJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserDto findById(Long userId) {

        String sql = """
            SELECT id, username, email, phone
            FROM users
            WHERE id = ?
        """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> new UserDto(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("phone")
                ),
                userId
        );
    }
}

