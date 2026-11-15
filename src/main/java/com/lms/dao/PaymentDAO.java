package com.lms.dao;

import com.lms.model.PaymentOrder;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

/** Persistence for payment orders and verified SePay IPN updates. */
public class PaymentDAO extends DBContext {

    public PaymentOrder createOrReusePending(long userId, long courseId, BigDecimal amount)
            throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                long registrationId;
                String registrationStatus;
                String registrationSql = """
                        INSERT INTO registration (user_id, course_id, status)
                        VALUES (?, ?, 'PENDING_PAYMENT')
                        ON CONFLICT (user_id, course_id)
                        DO UPDATE SET
                            status = CASE
                                WHEN registration.status IN ('CANCELLED', 'EXPIRED') THEN 'PENDING_PAYMENT'
                                ELSE registration.status
                            END,
                            enrolled_at = CASE
                                WHEN registration.status IN ('CANCELLED', 'EXPIRED') THEN CURRENT_TIMESTAMP
                                ELSE registration.enrolled_at
                            END
                        RETURNING registration_id, status
                        """;
                try (PreparedStatement statement = connection.prepareStatement(registrationSql)) {
                    statement.setLong(1, userId);
                    statement.setLong(2, courseId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Could not create course registration");
                        }
                        registrationId = resultSet.getLong("registration_id");
                        registrationStatus = resultSet.getString("status");
                    }
                }

                if ("ACTIVE".equalsIgnoreCase(registrationStatus)
                        || "COMPLETED".equalsIgnoreCase(registrationStatus)) {
                    throw new IllegalStateException("User already has access to this course");
                }

                Optional<PaymentOrder> pending = findPendingForRegistration(connection, registrationId);
                if (pending.isPresent()) {
                    connection.commit();
                    return pending.get();
                }

                String invoiceNumber = "LMS-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
                String paymentSql = """
                        INSERT INTO payment_order
                            (registration_id, provider, invoice_number, amount, currency, status)
                        VALUES (?, 'SEPAY', ?, ?, 'VND', 'PENDING')
                        RETURNING payment_id, created_at
                        """;
                long paymentId;
                LocalDateTimeHolder createdAt = new LocalDateTimeHolder();
                try (PreparedStatement statement = connection.prepareStatement(paymentSql)) {
                    statement.setLong(1, registrationId);
                    statement.setString(2, invoiceNumber);
                    statement.setBigDecimal(3, amount);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Could not create payment order");
                        }
                        paymentId = resultSet.getLong("payment_id");
                        Timestamp timestamp = resultSet.getTimestamp("created_at");
                        createdAt.value = timestamp == null ? null : timestamp.toLocalDateTime();
                    }
                }

                PaymentOrder order = new PaymentOrder();
                order.setPaymentId(paymentId);
                order.setRegistrationId(registrationId);
                order.setCourseId(courseId);
                order.setUserId(userId);
                order.setInvoiceNumber(invoiceNumber);
                order.setProvider("SEPAY");
                order.setStatus("PENDING");
                order.setAmount(amount);
                order.setCurrency("VND");
                order.setCreatedAt(createdAt.value);
                connection.commit();
                return order;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    public Optional<PaymentOrder> findByIdForUser(long paymentId, long userId) throws SQLException {
        String sql = SELECT_PAYMENT + " WHERE p.payment_id = ? AND r.user_id = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, paymentId);
            statement.setLong(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<PaymentOrder> findByInvoiceNumber(String invoiceNumber) throws SQLException {
        String sql = SELECT_PAYMENT + " WHERE p.invoice_number = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, invoiceNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    /** Marks the payment and registration together; returns false for a duplicate paid IPN. */
    public boolean markPaid(String invoiceNumber, BigDecimal amount,
                            String providerOrderId, String providerTransactionId)
            throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                long paymentId;
                long registrationId;
                BigDecimal storedAmount;
                String status;
                String sql = """
                        SELECT p.payment_id, p.registration_id, p.amount, p.status
                        FROM payment_order p
                        WHERE p.invoice_number = ?
                        FOR UPDATE
                        """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, invoiceNumber);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            throw new SQLException("Payment invoice was not found");
                        }
                        paymentId = resultSet.getLong("payment_id");
                        registrationId = resultSet.getLong("registration_id");
                        storedAmount = resultSet.getBigDecimal("amount");
                        status = resultSet.getString("status");
                    }
                }

                if (storedAmount.compareTo(amount) != 0) {
                    throw new SQLException("Payment amount does not match the invoice");
                }
                if ("PAID".equalsIgnoreCase(status)) {
                    connection.commit();
                    return false;
                }
                if (!"PENDING".equalsIgnoreCase(status)) {
                    throw new SQLException("Payment is not pending");
                }

                String activateSql = """
                        UPDATE registration
                        SET status = 'ACTIVE'
                        WHERE registration_id = ? AND status = 'PENDING_PAYMENT'
                        """;
                try (PreparedStatement statement = connection.prepareStatement(activateSql)) {
                    statement.setLong(1, registrationId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Registration is not waiting for payment");
                    }
                }

                String updateSql = """
                        UPDATE payment_order
                        SET status = 'PAID', provider_order_id = ?,
                            provider_transaction_id = ?, updated_at = CURRENT_TIMESTAMP
                        WHERE payment_id = ? AND status = 'PENDING'
                        """;
                try (PreparedStatement statement = connection.prepareStatement(updateSql)) {
                    statement.setString(1, providerOrderId);
                    statement.setString(2, providerTransactionId);
                    statement.setLong(3, paymentId);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Payment status could not be updated");
                    }
                }

                connection.commit();
                return true;
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private Optional<PaymentOrder> findPendingForRegistration(Connection connection, long registrationId)
            throws SQLException {
        String sql = SELECT_PAYMENT + " WHERE p.registration_id = ? AND p.status = 'PENDING' FOR UPDATE OF p";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, registrationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    private static final String SELECT_PAYMENT = """
            SELECT p.payment_id, p.registration_id, r.course_id, r.user_id,
                   p.invoice_number, p.provider, p.status, p.amount, p.currency,
                   p.created_at, c.title AS course_title
            FROM payment_order p
            JOIN registration r ON r.registration_id = p.registration_id
            JOIN course c ON c.course_id = r.course_id
            """;

    private PaymentOrder map(ResultSet resultSet) throws SQLException {
        PaymentOrder order = new PaymentOrder();
        order.setPaymentId(resultSet.getLong("payment_id"));
        order.setRegistrationId(resultSet.getLong("registration_id"));
        order.setCourseId(resultSet.getLong("course_id"));
        order.setUserId(resultSet.getLong("user_id"));
        order.setInvoiceNumber(resultSet.getString("invoice_number"));
        order.setProvider(resultSet.getString("provider"));
        order.setStatus(resultSet.getString("status"));
        order.setAmount(resultSet.getBigDecimal("amount"));
        order.setCurrency(resultSet.getString("currency"));
        order.setCourseTitle(resultSet.getString("course_title"));
        Timestamp timestamp = resultSet.getTimestamp("created_at");
        order.setCreatedAt(timestamp == null ? null : timestamp.toLocalDateTime());
        return order;
    }

    private static final class LocalDateTimeHolder {
        private java.time.LocalDateTime value;
    }
}
