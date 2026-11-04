package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/** Read-only account details and course statistics shown on the profile screen. */
public class UserProfileDAO extends DBContext {

    public Optional<ProfileSummary> findByUserId(long userId) throws SQLException {
        String sql = """
                SELECT u.full_name,
                       u.email,
                       u.created_at,
                       COUNT(r.registration_id)::INTEGER AS registered_course_count,
                       COUNT(r.registration_id) FILTER (WHERE r.status = 'COMPLETED')::INTEGER
                           AS completed_course_count
                FROM "user" u
                LEFT JOIN registration r
                    ON r.user_id = u.user_id
                   AND r.status IN ('ACTIVE', 'COMPLETED')
                WHERE u.user_id = ?
                GROUP BY u.user_id, u.full_name, u.email, u.created_at
                """;

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new ProfileSummary(
                        resultSet.getString("full_name"),
                        resultSet.getString("email"),
                        resultSet.getTimestamp("created_at"),
                        resultSet.getInt("registered_course_count"),
                        resultSet.getInt("completed_course_count")));
            }
        }
    }

    public record ProfileSummary(
            String fullName,
            String email,
            Timestamp createdAt,
            int registeredCourseCount,
            int completedCourseCount) {

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }

        public Timestamp getCreatedAt() {
            return createdAt;
        }

        public int getRegisteredCourseCount() {
            return registeredCourseCount;
        }

        public int getCompletedCourseCount() {
            return completedCourseCount;
        }
    }
}
