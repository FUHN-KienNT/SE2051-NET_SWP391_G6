/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lms.dao;

import com.lms.model.Registration;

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
        return r;
    }
}