package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Optional;

/** Account details and course statistics shown on the profile screen. */
public class UserProfileDAO extends DBContext {

    public Optional<ProfileSummary> findByUserId(long userId) throws SQLException {
        String sql = """
                SELECT u.full_name,
                       u.email,
                       u.created_at,
                       u.phone,
                       u.address,
                       u.status,
                       (u.avatar IS NOT NULL) AS has_avatar,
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
                        resultSet.getString("phone"),
                        resultSet.getString("address"),
                        resultSet.getString("status"),
                        resultSet.getBoolean("has_avatar"),
                        resultSet.getInt("registered_course_count"),
                        resultSet.getInt("completed_course_count")));
            }
        }
    }

    /**
     * Updates only profile fields backed by the user table. A missing avatar keeps the current one.
     */
    public boolean updateProfile(long userId, String fullName, String phone, String address,
            byte[] avatar, String avatarType) throws SQLException {
        boolean hasNewAvatar = avatar != null && avatar.length > 0;
        String sql = hasNewAvatar
                ? """
                  UPDATE "user"
                  SET full_name = ?, phone = ?, address = ?, avatar = ?, avatar_type = ?
                  WHERE user_id = ?
                  """
                : """
                  UPDATE "user"
                  SET full_name = ?, phone = ?, address = ?
                  WHERE user_id = ?
                  """;

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setString(3, address);
            if (hasNewAvatar) {
                statement.setBytes(4, avatar);
                statement.setString(5, avatarType);
                statement.setLong(6, userId);
            } else {
                statement.setLong(4, userId);
            }
            return statement.executeUpdate() == 1;
        }
    }

    public Optional<Avatar> findAvatar(long userId) throws SQLException {
        String sql = "SELECT avatar, avatar_type FROM \"user\" WHERE user_id = ? AND avatar IS NOT NULL";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Avatar(
                        resultSet.getBytes("avatar"), resultSet.getString("avatar_type")));
            }
        }
    }

    public record ProfileSummary(
            String fullName,
            String email,
            Timestamp createdAt,
            String phone,
            String address,
            String status,
            boolean hasAvatar,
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

        public String getPhone() {
            return phone;
        }

        public String getAddress() {
            return address;
        }

        public String getStatus() {
            return status;
        }

        public boolean isHasAvatar() {
            return hasAvatar;
        }

        public int getRegisteredCourseCount() {
            return registeredCourseCount;
        }

        public int getCompletedCourseCount() {
            return completedCourseCount;
        }
    }

    public record Avatar(byte[] data, String contentType) {
        public Avatar {
            data = Arrays.copyOf(data, data.length);
        }

        @Override
        public byte[] data() {
            return Arrays.copyOf(data, data.length);
        }
    }
}
