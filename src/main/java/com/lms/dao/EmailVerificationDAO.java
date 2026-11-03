package com.lms.dao;

import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;

/** Database operations for one-time email verification codes. */
public class EmailVerificationDAO extends DBContext {

    public long createPendingUser(User user, String otpToken, Instant expiresAt) throws SQLException {
        String insertUser = """
                INSERT INTO "user" (role_id, full_name, email, password, status)
                VALUES (?, ?, ?, ?, 'INACTIVE')
                RETURNING user_id
                """;
        String insertCode = """
                INSERT INTO email_verification_token (user_id, otp_token, expires_at)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                long userId;
                try (PreparedStatement statement = connection.prepareStatement(insertUser)) {
                    statement.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
                    statement.setString(2, user.getFullName());
                    statement.setString(3, user.getEmail());
                    statement.setString(4, user.getPassword());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Could not create the pending user account.");
                        }
                        userId = resultSet.getLong("user_id");
                    }
                }

                insertVerificationCode(connection, insertCode, userId, otpToken, expiresAt);
                connection.commit();
                return userId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /** Issues a replacement code only for an inactive account, with a 60-second cooldown. */
    public boolean issueCodeForPendingEmail(String email, String otpToken, Instant expiresAt)
            throws SQLException {
        return updatePendingEmailAndIssueCode(email, email, otpToken, expiresAt);
    }

    /** Returns the remaining resend cooldown in seconds for a pending account. */
    public int getResendCooldownSeconds(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return 0;
        }

        String sql = """
                SELECT COALESCE(
                    GREATEST(0, CEIL(EXTRACT(EPOCH FROM (
                        MAX(t.created_at) + INTERVAL '60 seconds' - CURRENT_TIMESTAMP
                    )))::INTEGER),
                    0
                )
                FROM email_verification_token t
                JOIN "user" u ON u.user_id = t.user_id
                WHERE LOWER(u.email) = LOWER(?)
                  AND u.status = 'INACTIVE'
                """;

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    /** Updates a pending account's email and issues a new code in the same transaction. */
    public boolean updatePendingEmailAndIssueCode(String currentEmail, String newEmail,
                                                 String otpToken, Instant expiresAt)
            throws SQLException {
        if (currentEmail == null || currentEmail.isBlank()
                || newEmail == null || newEmail.isBlank()) {
            return false;
        }

        String findPendingUser = """
                SELECT user_id
                FROM "user"
                WHERE LOWER(email) = LOWER(?) AND status = 'INACTIVE'
                FOR UPDATE
                """;

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Long userId = null;
                try (PreparedStatement statement = connection.prepareStatement(findPendingUser)) {
                    statement.setString(1, currentEmail.trim());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            userId = resultSet.getLong("user_id");
                        }
                    }
                }

                if (userId == null || hasRecentToken(connection, userId)) {
                    connection.commit();
                    return false;
                }

                if (!currentEmail.trim().equalsIgnoreCase(newEmail.trim())) {
                    try (PreparedStatement statement = connection.prepareStatement("""
                            SELECT 1
                            FROM "user"
                            WHERE LOWER(email) = LOWER(?) AND user_id <> ?
                            LIMIT 1
                            """)) {
                        statement.setString(1, newEmail.trim());
                        statement.setLong(2, userId);
                        try (ResultSet resultSet = statement.executeQuery()) {
                            if (resultSet.next()) {
                                connection.commit();
                                return false;
                            }
                        }
                    }

                    try (PreparedStatement statement = connection.prepareStatement("""
                            UPDATE "user"
                            SET email = ?
                            WHERE user_id = ? AND status = 'INACTIVE'
                            """)) {
                        statement.setString(1, newEmail.trim());
                        statement.setLong(2, userId);
                        if (statement.executeUpdate() != 1) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE email_verification_token
                        SET used_at = CURRENT_TIMESTAMP
                        WHERE user_id = ? AND used_at IS NULL
                        """)) {
                    statement.setLong(1, userId);
                    statement.executeUpdate();
                }

                insertVerificationCode(connection,
                        "INSERT INTO email_verification_token (user_id, otp_token, expires_at) VALUES (?, ?, ?)",
                        userId, otpToken, expiresAt);
                connection.commit();
                return true;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }
    //Active user for code
    public boolean activateUserForCode(String email, String otpToken) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Long userId = null;
                Long tokenId = null;
                String storedOtpToken = null;
                int failedAttempts = 0;
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT t.token_id, t.user_id, t.otp_token, t.failed_attempts
                        FROM email_verification_token t
                        JOIN "user" u ON u.user_id = t.user_id
                        WHERE LOWER(u.email) = LOWER(?)
                          AND u.status = 'INACTIVE'
                          AND t.otp_token IS NOT NULL
                          AND t.used_at IS NULL
                          AND t.expires_at > CURRENT_TIMESTAMP
                        ORDER BY t.created_at DESC
                        LIMIT 1
                        FOR UPDATE OF t
                        """)) {
                    statement.setString(1, email.trim());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            tokenId = resultSet.getLong("token_id");
                            userId = resultSet.getLong("user_id");
                            storedOtpToken = resultSet.getString("otp_token").trim();
                            failedAttempts = resultSet.getInt("failed_attempts");
                        }
                    }
                }

                if (userId == null || tokenId == null || failedAttempts >= 5) {
                    connection.commit();
                    return false;
                }

                boolean codeMatches = storedOtpToken.equals(otpToken);
                if (!codeMatches) {
                    try (PreparedStatement statement = connection.prepareStatement("""
                            UPDATE email_verification_token
                            SET failed_attempts = failed_attempts + 1
                            WHERE token_id = ? AND used_at IS NULL AND failed_attempts < 5
                            """)) {
                        statement.setLong(1, tokenId);
                        statement.executeUpdate();
                    }
                    connection.commit();
                    return false;
                }

                int activated;
                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE "user"
                        SET status = 'ACTIVE'
                        WHERE user_id = ? AND status = 'INACTIVE'
                        """)) {
                    statement.setLong(1, userId);
                    activated = statement.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE email_verification_token
                        SET used_at = CURRENT_TIMESTAMP
                        WHERE token_id = ? AND used_at IS NULL
                        """)) {
                    statement.setLong(1, tokenId);
                    statement.executeUpdate();
                }

                connection.commit();
                return activated == 1;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private boolean hasRecentToken(Connection connection, long userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT 1
                FROM email_verification_token
                WHERE user_id = ?
                  AND created_at > CURRENT_TIMESTAMP - INTERVAL '60 seconds'
                LIMIT 1
                """)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private void insertVerificationCode(Connection connection, String sql, long userId,
                                        String otpToken, Instant expiresAt) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, otpToken);
            statement.setTimestamp(3, Timestamp.from(expiresAt));
            statement.executeUpdate();
        }
    }
}
