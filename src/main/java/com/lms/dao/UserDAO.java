package com.lms.dao;

import com.lms.model.Role;
import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object cho thực thể User dựa trên bảng "user" trong ERD.
 */
public class UserDAO extends DBContext implements BaseDao<User, Long> {

    private static final String USER_COLUMNS = "user_id, role_id, full_name, email, password, status";

    public Optional<User> findByEmailAndPassword(String email, String password)
            throws SQLException {
        if (email == null || password == null) {
            return Optional.empty();
        }

        String sql = "SELECT " + USER_COLUMNS
                + " FROM \"user\""
                + " WHERE LOWER(email) = LOWER(?)"
                + " AND password = ?"
                + " AND status = 'ACTIVE'";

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

        String sql = "SELECT " + USER_COLUMNS
                + " FROM \"user\""
                + " WHERE LOWER(email) = LOWER(?)"
                + " AND password = ?"
                + " AND status = 'INACTIVE'";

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

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT " + USER_COLUMNS
                + " FROM \"user\" WHERE user_id = ?";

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
        String sql = "SELECT " + USER_COLUMNS + " FROM \"user\" ORDER BY user_id";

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
        if (user == null) {
            return false;
        }

        String sql = "INSERT INTO \"user\""
                + " (role_id, full_name, email, password, status)"
                + " VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPassword());
            statement.setString(5, user.getStatus() != null ? user.getStatus() : "INACTIVE");
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateUser(User user) throws SQLException {
        if (user == null || user.getUserId() == null) {
            return false;
        }

        String sql = """
                UPDATE "user"
                SET full_name = ?,
                    email = ?,
                    role_id = ?,
                    status = ?
                WHERE user_id = ?
                """;

        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setLong(3, user.getRoleId() != null ? user.getRoleId() : 4L);
            statement.setString(4, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            statement.setLong(5, user.getUserId());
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
        user.setStatus(resultSet.getString("status"));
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

    public List<Role> findAllRoles() {
        List<Role> roles = new ArrayList<>();

        String sql = "SELECT role_id, role_name FROM role ORDER BY role_id";

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getLong("role_id"));
                role.setRoleName(rs.getString("role_name"));
                roles.add(role);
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

        StringBuilder sql = new StringBuilder(
                "SELECT user_id, role_id, full_name, email, password, status "
                + "FROM \"user\" WHERE 1=1"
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

        sql.append(" ORDER BY user_id LIMIT ? OFFSET ?");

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
}
