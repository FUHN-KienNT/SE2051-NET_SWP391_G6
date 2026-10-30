package com.lms.dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

/** Database operations for short-lived, single-use password reset codes. */
public class PasswordResetDAO extends DBContext {

    public IssueCodeResult issueCode(String email, String code, Instant expiresAt) throws SQLException {
        if (email == null || email.isBlank() || code == null || !code.matches("\\d{6}")
                || expiresAt == null) {
            return new IssueCodeResult(IssueCodeStatus.INVALID_EMAIL, null);
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                ResetAccount account = null;
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT user_id, full_name, email
                        FROM "user"
                        WHERE LOWER(email) = LOWER(?) AND status IN ('ACTIVE', 'INACTIVE')
                        FOR UPDATE
                        """)) {
                    statement.setString(1, email.trim());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            account = new ResetAccount(resultSet.getLong("user_id"),
                                    resultSet.getString("full_name"), resultSet.getString("email"));
                        }
                    }
                }

                if (account == null) {
                    connection.commit();
                    return new IssueCodeResult(IssueCodeStatus.EMAIL_NOT_FOUND, null);
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT 1 FROM password_reset_token
                        WHERE user_id = ? AND otp_code IS NOT NULL AND used_at IS NULL
                          AND created_at > CURRENT_TIMESTAMP - INTERVAL '60 seconds'
                        LIMIT 1
                        """)) {
                    statement.setLong(1, account.userId());
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            connection.commit();
                            return new IssueCodeResult(IssueCodeStatus.RATE_LIMITED, account);
                        }
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE password_reset_token
                        SET used_at = CURRENT_TIMESTAMP
                        WHERE user_id = ? AND used_at IS NULL
                        """)) {
                    statement.setLong(1, account.userId());
                    statement.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        INSERT INTO password_reset_token (user_id, otp_code, expires_at)
                        VALUES (?, ?, ?)
                        """)) {
                    statement.setLong(1, account.userId());
                    statement.setString(2, code);
                    statement.setTimestamp(3, Timestamp.from(expiresAt));
                    statement.executeUpdate();
                }

                connection.commit();
                return new IssueCodeResult(IssueCodeStatus.ISSUED, account);
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /** Atomically checks the latest valid code and changes the user's password. */
    public boolean consumeCodeAndUpdatePassword(String email, String code, String passwordHash)
            throws SQLException {
        if (email == null || email.isBlank() || code == null || !code.matches("\\d{6}")
                || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }

        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Long tokenId = null;
                Long userId = null;
                String storedCode = null;
                int failedAttempts = 0;
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT t.token_id, t.user_id, t.otp_code, t.failed_attempts
                        FROM password_reset_token t
                        JOIN "user" u ON u.user_id = t.user_id
                        WHERE LOWER(u.email) = LOWER(?)
                          AND u.status IN ('ACTIVE', 'INACTIVE')
                          AND t.otp_code IS NOT NULL AND t.used_at IS NULL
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
                            storedCode = resultSet.getString("otp_code").trim();
                            failedAttempts = resultSet.getInt("failed_attempts");
                        }
                    }
                }

                if (tokenId == null || userId == null || failedAttempts >= 5) {
                    connection.commit();
                    return false;
                }

                boolean codeMatches = MessageDigest.isEqual(
                        storedCode.getBytes(StandardCharsets.US_ASCII),
                        code.getBytes(StandardCharsets.US_ASCII));
                if (!codeMatches) {
                    try (PreparedStatement statement = connection.prepareStatement("""
                            UPDATE password_reset_token
                            SET failed_attempts = failed_attempts + 1
                            WHERE token_id = ? AND used_at IS NULL AND failed_attempts < 5
                            """)) {
                        statement.setLong(1, tokenId);
                        statement.executeUpdate();
                    }
                    connection.commit();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE "user" SET password = ?
                        WHERE user_id = ? AND status IN ('ACTIVE', 'INACTIVE')
                        """)) {
                    statement.setString(1, passwordHash);
                    statement.setLong(2, userId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE password_reset_token
                        SET used_at = CURRENT_TIMESTAMP
                        WHERE user_id = ? AND used_at IS NULL
                        """)) {
                    statement.setLong(1, userId);
                    statement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /** Invalidates a code if SMTP delivery failed so the user can retry immediately. */
    public void invalidateCode(long userId, String code) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     UPDATE password_reset_token
                     SET used_at = CURRENT_TIMESTAMP
                     WHERE user_id = ? AND otp_code = ? AND used_at IS NULL
                     """)) {
            statement.setLong(1, userId);
            statement.setString(2, code);
            statement.executeUpdate();
        }
    }

    public enum IssueCodeStatus {
        ISSUED,
        EMAIL_NOT_FOUND,
        RATE_LIMITED,
        INVALID_EMAIL
    }

    public record IssueCodeResult(IssueCodeStatus status, ResetAccount account) {
    }

    public record ResetAccount(long userId, String fullName, String email) {
    }
}
