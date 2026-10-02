package com.lms.dao;

import com.lms.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object cho thực thể User dựa trên bảng "user" trong ERD. Cột:
 * user_id (PK), role_id (FK), full_name, email, password, status
 */
public class UserDAO extends DBContext implements BaseDao<User, Long> {

    @Override
    public Optional<User> findUser(String email, String password) {
        if (email == null || password == null) {
            return Optional.empty();
        }

        String sql = "SELECT user_id, role_id, full_name, email, password, status FROM \"user\" WHERE LOWER(email) = LOWER(?) AND password = ?";

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        } catch (SQLException e) {
            try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement("SELECT user_id, role_id, full_name, email, password, status FROM users WHERE LOWER(email) = LOWER(?) AND password = ?")) {
                ps.setString(1, email.trim());
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapUser(rs));
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT user_id, role_id, full_name, email, password, status FROM \"user\" WHERE user_id = ?";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        } catch (SQLException e) {
            try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE user_id = ? OR id = ?")) {
                ps.setLong(1, id);
                ps.setLong(2, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapUser(rs));
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, role_id, full_name, email, password, status FROM \"user\"";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM users"); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return list;
    }

    public boolean existsByEmail(String email) {
        if (email == null) {
            return false;
        }
        String sql = "SELECT 1 FROM \"user\" WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return true;
                }
            }
        } catch (SQLException e) {
            try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)")) {
                ps.setString(1, email.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return true;
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }

    public boolean insert(User user) {
        if (user == null) {
            return false;
        }
        String sql = "INSERT INTO \"user\" (role_id, full_name, email, password, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement("INSERT INTO users (role_id, full_name, email, password, status) VALUES (?, ?, ?, ?, ?)")) {
                ps.setLong(1, user.getRoleId() != null ? user.getRoleId() : 4L);
                ps.setString(2, user.getFullName());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getPassword());
                ps.setString(5, user.getStatus() != null ? user.getStatus() : "ACTIVE");
                return ps.executeUpdate() > 0;
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setRoleId(rs.getLong("role_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setStatus(rs.getString("status"));
        return user;
    }

    public boolean updateUser(User user) {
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

        try (Connection conn = openConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setLong(3, user.getRoleId());
            ps.setString(4, user.getStatus());
            ps.setLong(5, user.getUserId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Cannot update user", e);
        }
    }
}
