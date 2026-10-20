package com.lms.dao;

import com.lms.model.Role;
import com.lms.model.Setting;
import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object cho thực thể User dựa trên bảng "user" trong ERD.
 * Role của user được lưu trong bảng setting (setting_type = 'ROLE').
 */
public class UserDAO extends DBContext implements BaseDao<User, Long> {

    /** Không SELECT cột avatar (BYTEA) để danh sách nhẹ; chỉ trả về cờ has_avatar. */
    private static final String SELECT_USER = """
            SELECT u.user_id, u.role_id, u.full_name, u.email, u.password, u.status,
                   u.google_sub, u.google_password_email_sent,
                   u.phone, u.address, u.note,
                   (u.avatar IS NOT NULL) AS has_avatar,
                   r.setting_name AS role_name
            FROM "user" u
            LEFT JOIN setting r ON r.setting_id = u.role_id AND r.setting_type = 'ROLE'
            """;

    public Optional<User> findByEmailAndPassword(String email, String password)
            throws SQLException {
        if (email == null || password == null) {
            return Optional.empty();
        }

        String sql = SELECT_USER
                + " WHERE LOWER(u.email) = LOWER(?)"
                + " AND u.password = ?"
                + " AND u.status = 'ACTIVE'";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapUser(resultSet))
                        : Optional.empty();
            }
        }
    }

    /** Returns a matching account only when it is waiting for email verification. */
    public Optional<User> findInactiveByEmailAndPassword(String email, String password)
            throws SQLException {
        if (email == null || password == null) {
            return Optional.empty();
        }

        String sql = SELECT_USER
                + " WHERE LOWER(u.email) = LOWER(?)"
                + " AND u.password = ?"
                + " AND u.status = 'INACTIVE'";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapUser(resultSet))
                        : Optional.empty();
            }
        }
    }

    /** Loads an account by email and status so authentication can verify encoded passwords. */
    public Optional<User> findByEmailAndStatus(String email, String status) throws SQLException {
        if (email == null || email.isBlank() || status == null || status.isBlank()) {
            return Optional.empty();
        }

        String sql = SELECT_USER + " WHERE LOWER(u.email) = LOWER(?) AND u.status = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            statement.setString(2, status.trim().toUpperCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<User> findByGoogleSub(String googleSub) throws SQLException {
        if (googleSub == null || googleSub.isBlank()) {
            return Optional.empty();
        }
        String sql = SELECT_USER + " WHERE u.google_sub = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, googleSub);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String sql = SELECT_USER + " WHERE LOWER(u.email) = LOWER(?)";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }
        }
    }

    /** Creates an active student account with a Google identity and hashed temporary password. */
    public Optional<User> insertGoogleAccount(String fullName, String email,
            String passwordHash, String googleSub) throws SQLException {
        String sql = """
                INSERT INTO "user"
                    (role_id, full_name, email, password, google_sub, google_password_email_sent, status)
                VALUES (4, ?, ?, ?, ?, FALSE, 'ACTIVE')
                RETURNING user_id
                """;
        long userId;
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setString(4, googleSub);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                userId = resultSet.getLong("user_id");
            }
        }
        return findById(userId);
    }

    /** Links a verified Google identity and activates a matching account without email OTP. */
    public boolean linkGoogleIdentity(long userId, String googleSub) throws SQLException {
        String sql = """
                UPDATE "user"
                SET google_sub = ?,
                    status = 'ACTIVE',
                    google_password_email_sent = TRUE
                WHERE user_id = ?
                  AND google_sub IS NULL
                  AND status IN ('ACTIVE', 'INACTIVE')
                """;
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, googleSub);
                    statement.setLong(2, userId);
                    updated = statement.executeUpdate();
                }
                if (updated == 1) {
                    try (PreparedStatement statement = connection.prepareStatement("""
                            UPDATE email_verification_token
                            SET used_at = CURRENT_TIMESTAMP
                            WHERE user_id = ? AND used_at IS NULL
                            """)) {
                        statement.setLong(1, userId);
                        statement.executeUpdate();
                    }
                }
                connection.commit();
                return updated == 1;
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public boolean updatePassword(Long userId, String passwordValue) throws SQLException {
        if (userId == null || passwordValue == null || passwordValue.isBlank()) {
            return false;
        }
        String sql = "UPDATE \"user\" SET password = ? WHERE user_id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordValue);
            statement.setLong(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    /** Stores a newly generated password hash while an initial credential email is pending. */
    public boolean replaceUnsentGooglePassword(Long userId, String passwordHash) throws SQLException {
        if (userId == null || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        String sql = """
                UPDATE "user" SET password = ?
                WHERE user_id = ? AND google_sub IS NOT NULL AND google_password_email_sent = FALSE
                """;
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean markGooglePasswordEmailSent(Long userId) throws SQLException {
        if (userId == null) {
            return false;
        }
        String sql = """
                UPDATE "user" SET google_password_email_sent = TRUE
                WHERE user_id = ? AND google_sub IS NOT NULL
                """;
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }

        String sql = SELECT_USER + " WHERE u.user_id = ?";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(mapUser(resultSet))
                        : Optional.empty();
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = SELECT_USER + " ORDER BY u.user_id";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
        }

        return users;
    }

    public boolean existsByEmail(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM \"user\" WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    @Override
    public boolean insert(User user) throws SQLException {
        return insert(user, null, null);
    }

    /** Thêm user kèm ảnh đại diện (có thể null). */
    public boolean insert(User user, byte[] avatar, String avatarType) throws SQLException {
        if (user == null) {
            return false;
        }

        String sql = "INSERT INTO \"user\""
                + " (role_id, full_name, email, password, status, phone, address, note, avatar, avatar_type)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPassword());
            statement.setString(5, user.getStatus() != null ? user.getStatus() : "INACTIVE");
            statement.setString(6, user.getPhone());
            statement.setString(7, user.getAddress());
            statement.setString(8, user.getNote());
            if (avatar != null && avatar.length > 0) {
                statement.setBytes(9, avatar);
                statement.setString(10, avatarType);
            } else {
                statement.setNull(9, Types.BINARY);
                statement.setNull(10, Types.VARCHAR);
            }
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Admin cập nhật user. Chỉ cập nhật các trường được phép:
     * role, status, address, note (id, full name, email, phone không đổi).
     */
    public boolean updateUser(User user) throws SQLException {
        if (user == null || user.getUserId() == null) {
            return false;
        }

        String sql = """
                UPDATE "user"
                SET role_id = ?,
                    status = ?,
                    address = ?,
                    note = ?
                WHERE user_id = ?
                """;

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
            statement.setString(2, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            statement.setString(3, user.getAddress());
            statement.setString(4, user.getNote());
            statement.setLong(5, user.getUserId());
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Cập nhật thông tin cá nhân của người dùng (Profile):
     * full_name, phone, address.
     */
    public boolean updateProfile(long userId, String fullName, String phone, String address) throws SQLException {
        String sql = """
                UPDATE "user"
                SET full_name = ?,
                    phone = ?,
                    address = ?
                WHERE user_id = ?
                """;
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setString(3, address);
            statement.setLong(4, userId);
            return statement.executeUpdate() == 1;
        }
    }

    /** Cập nhật ảnh đại diện (lưu trực tiếp vào DB). */
    public boolean updateAvatar(long userId, byte[] avatar, String avatarType) throws SQLException {
        String sql = "UPDATE \"user\" SET avatar = ?, avatar_type = ? WHERE user_id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBytes(1, avatar);
            statement.setString(2, avatarType);
            statement.setLong(3, userId);
            return statement.executeUpdate() == 1;
        }
    }

    /** Trả về [bytes, contentType] của ảnh đại diện, hoặc empty nếu chưa có. */
    public Optional<Avatar> findAvatar(long userId) throws SQLException {
        String sql = "SELECT avatar, avatar_type FROM \"user\" WHERE user_id = ? AND avatar IS NOT NULL";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Avatar(rs.getBytes("avatar"), rs.getString("avatar_type")));
                }
            }
        }
        return Optional.empty();
    }

    /** Active / deactive tài khoản (status ACTIVE thì được đăng nhập). */
    public boolean updateStatus(long userId, String status) throws SQLException {
        String sql = "UPDATE \"user\" SET status = ? WHERE user_id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setLong(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setUserId(resultSet.getLong("user_id"));
        user.setRoleId(resultSet.getLong("role_id"));
        user.setFullName(resultSet.getString("full_name"));
        user.setEmail(resultSet.getString("email"));
        user.setPassword(resultSet.getString("password"));
        user.setGoogleSub(resultSet.getString("google_sub"));
        user.setGooglePasswordEmailSent(resultSet.getBoolean("google_password_email_sent"));
        user.setStatus(resultSet.getString("status"));
        user.setPhone(resultSet.getString("phone"));
        user.setAddress(resultSet.getString("address"));
        user.setNote(resultSet.getString("note"));
        user.setHasAvatar(resultSet.getBoolean("has_avatar"));
        user.setRoleName(resultSet.getString("role_name"));
        return user;
    }

    public boolean existsByEmailExceptId(String email, Long userId) {
        if (email == null || userId == null) {
            return false;
        }

        String sql = """
        SELECT 1
        FROM "user"
        WHERE LOWER(email) = LOWER(?)
          AND user_id <> ?
    """;

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Cannot check duplicate email", e);
        }
    }

    /** Lấy danh sách role từ bảng setting (setting_type = 'ROLE'). */
    public List<Role> findAllRoles() {
        List<Role> roles = new ArrayList<>();

        String sql = "SELECT setting_id, setting_name FROM setting"
                + " WHERE setting_type = ? AND status = 'ACTIVE'"
                + " ORDER BY display_order, setting_id";

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Setting.TYPE_ROLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Role role = new Role();
                    role.setRoleId(rs.getLong("setting_id"));
                    role.setRoleName(rs.getString("setting_name"));
                    roles.add(role);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return roles;
    }

    public List<User> searchUsers(
            String search,
            Long roleId,
            String status,
            int offset,
            int limit) {

        List<User> users = new ArrayList<>();

        StringBuilder sql = new StringBuilder(SELECT_USER).append(" WHERE 1=1");

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(u.full_name) LIKE LOWER(?) ");
            sql.append(" OR LOWER(u.email) LIKE LOWER(?))");
        }

        if (roleId != null) {
            sql.append(" AND u.role_id = ?");
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND u.status = ?");
        }

        sql.append(" ORDER BY u.user_id LIMIT ? OFFSET ?");

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (search != null && !search.trim().isEmpty()) {
                String keyword = "%" + search.trim() + "%";
                ps.setString(index++, keyword);
                ps.setString(index++, keyword);
            }

            if (roleId != null) {
                ps.setLong(index++, roleId);
            }

            if (status != null && !status.isBlank()) {
                ps.setString(index++, status);
            }

            ps.setInt(index++, limit);
            ps.setInt(index++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return users;
    }

    public int countSearchUsers(
            String search,
            Long roleId,
            String status) {

        int count = 0;

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM \"user\" WHERE 1=1"
        );

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(full_name) LIKE LOWER(?) ");
            sql.append(" OR LOWER(email) LIKE LOWER(?))");
        }

        if (roleId != null) {
            sql.append(" AND role_id = ?");
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
        }

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (search != null && !search.trim().isEmpty()) {
                String keyword = "%" + search.trim() + "%";
                ps.setString(index++, keyword);
                ps.setString(index++, keyword);
            }

            if (roleId != null) {
                ps.setLong(index++, roleId);
            }

            if (status != null && !status.isBlank()) {
                ps.setString(index++, status);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }

    /** Ảnh đại diện đọc từ DB. */
    public record Avatar(byte[] data, String contentType) {
    }
}
