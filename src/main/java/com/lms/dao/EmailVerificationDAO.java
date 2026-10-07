package com.lms.dao;

import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;

/** Database operations for one-time email verification tokens. */
public class EmailVerificationDAO extends DBContext {

    public long createPendingUser(User user, String tokenHash, Instant expiresAt) throws SQLException {
        String insertUser = """
                INSERT INTO "user" (role_id, full_name, email, password, status)
                VALUES (?, ?, ?, ?, 'INACTIVE')
                RETURNING user_id
                """;
        String insertToken = """
                INSERT INTO email_verification_token (user_id, token_hash, expires_at)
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

                insertToken(connection, insertToken, userId, tokenHash, expiresAt);
                connection.commit();
                return userId;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    /** Issues a replacement token only for an inactive account, with a 60-second cooldown. */
    public boolean issueTokenForPendingEmail(String email, String tokenHash, Instant expiresAt)
            throws SQLException {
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
                    statement.setString(1, email.trim());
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

                try (PreparedStatement statement = connection.prepareStatement("""
                        UPDATE email_verification_token
                        SET used_at = CURRENT_TIMESTAMP
                        WHERE user_id = ? AND used_at IS NULL
                        """)) {
                    statement.setLong(1, userId);
                    statement.executeUpdate();
                }

                insertToken(connection,
                        "INSERT INTO email_verification_token (user_id, token_hash, expires_at) VALUES (?, ?, ?)",
                        userId, tokenHash, expiresAt);
                connection.commit();
                return true;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public boolean activateUserForToken(String tokenHash) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Long userId = null;
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT user_id
                        FROM email_verification_token
                        WHERE token_hash = ?
                          AND used_at IS NULL
                          AND expires_at > CURRENT_TIMESTAMP
                        FOR UPDATE
                        """)) {
                    statement.setString(1, tokenHash);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (resultSet.next()) {
                            userId = resultSet.getLong("user_id");
                        }
                    }
                }

                if (userId == null) {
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
                        WHERE token_hash = ? AND used_at IS NULL
                        """)) {
                    statement.setString(1, tokenHash);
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

    private void insertToken(Connection connection, String sql, long userId,
                             String tokenHash, Instant expiresAt) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, tokenHash);
            statement.setTimestamp(3, Timestamp.from(expiresAt));
            statement.executeUpdate();
        }
    }
}
