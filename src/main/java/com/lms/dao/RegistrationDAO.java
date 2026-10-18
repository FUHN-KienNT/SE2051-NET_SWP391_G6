/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lms.dao;

import com.lms.model.Registration;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class RegistrationDAO extends DBContext {

    /** Đăng ký đang hiệu lực (đã thanh toán / đang học / hoàn thành). */
    public Optional<Registration> findActiveOrCompleted(long userId, long courseId) throws SQLException {
        String sql = """
                SELECT registration_id, user_id, course_id, status, enrolled_at
                FROM registration
                WHERE user_id = ? AND course_id = ?
                  AND status IN ('ACTIVE', 'COMPLETED')
                LIMIT 1
                """;
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Registration> findPendingPayment(long userId, long courseId) throws SQLException {
        String sql = """
                SELECT registration_id, user_id, course_id, status, enrolled_at
                FROM registration
                WHERE user_id = ? AND course_id = ?
                  AND status = 'PENDING_PAYMENT'
                LIMIT 1
                """;
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    /** Đăng ký miễn phí hoặc sau webhook: ACTIVE. */
    public long insertActive(long userId, long courseId) throws SQLException {
        return insert(userId, courseId, "ACTIVE");
    }

    /** Tạo / tái sử dụng PENDING_PAYMENT khi bấm Thanh toán. */
    public long upsertPendingPayment(long userId, long courseId) throws SQLException {
        Optional<Registration> pending = findPendingPayment(userId, courseId);
        if (pending.isPresent()) {
            return pending.get().getRegistrationId();
        }
        // Nếu từng CANCELLED/EXPIRED cùng unique (user, course) → update lại
        String updateSql = """
                UPDATE registration
                SET status = 'PENDING_PAYMENT', enrolled_at = CURRENT_TIMESTAMP
                WHERE user_id = ? AND course_id = ?
                  AND status IN ('CANCELLED', 'EXPIRED')
                RETURNING registration_id
                """;
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return insert(userId, courseId, "PENDING_PAYMENT");
    }

    private long insert(long userId, long courseId, String status) throws SQLException {
        String sql = """
                INSERT INTO registration (user_id, course_id, status)
                VALUES (?, ?, ?)
                RETURNING registration_id
                """;
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            ps.setString(3, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Insert registration failed");
    }

    private Registration map(ResultSet rs) throws SQLException {
        Registration r = new Registration();
        r.setRegistrationId(rs.getLong("registration_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setCourseId(rs.getLong("course_id"));
        r.setStatus(rs.getString("status"));
        java.sql.Timestamp ts = null;
        try {
            ts = rs.getTimestamp("enrolled_at");
        } catch (SQLException ignored) {
        }
        if (ts != null) {
            r.setEnrolledAt(ts.toLocalDateTime());
        }
        return r;
    }
        /**
     * Lịch sử đăng ký của 1 học viên (join course + category + instructor).
     * Sắp xếp enrolled_at mới nhất trước.
     */
    public List<Registration> findHistoryByUserId(long userId) throws SQLException {
        String sql = """
                SELECT r.registration_id,
                       r.user_id,
                       r.course_id,
                       r.status,
                       r.enrolled_at,
                       c.title          AS course_title,
                       c.price          AS original_price,
                       c.thumbnail,
                       cat.setting_name AS category_name,
                       u.full_name      AS instructor_name
                FROM registration r
                JOIN course c ON c.course_id = r.course_id
                LEFT JOIN setting cat ON cat.setting_id = c.category_id
                                     AND cat.setting_type = 'CATEGORY'
                LEFT JOIN "user" u ON u.user_id = c.created_by
                WHERE r.user_id = ?
                ORDER BY r.enrolled_at DESC NULLS LAST, r.registration_id DESC
                """;
        List<Registration> list = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHistory(rs));
                }
            }
        }
        return list;
    }

    private Registration mapHistory(ResultSet rs) throws SQLException {
        Registration r = map(rs);
        // enrolled_at
        java.sql.Timestamp ts = rs.getTimestamp("enrolled_at");
        if (ts != null) {
            r.setEnrolledAt(ts.toLocalDateTime());
        }
        r.setCourseTitle(rs.getString("course_title"));
        double price = rs.getDouble("original_price");
        r.setOriginalPrice(rs.wasNull() ? 0.0 : price);
        r.setTotalFee(r.getOriginalPrice());
        r.setCourseCategoryName(rs.getString("category_name"));
        r.setInstructorName(rs.getString("instructor_name"));
        // paymentStatus hiển thị theo status registration
        String st = r.getStatus();
        if ("PENDING_PAYMENT".equalsIgnoreCase(st)) {
            r.setPaymentStatus("PENDING");
        } else if ("ACTIVE".equalsIgnoreCase(st) || "COMPLETED".equalsIgnoreCase(st)) {
            r.setPaymentStatus("PAID_OR_FREE");
        } else {
            r.setPaymentStatus(st);
        }
        return r;
    }
}