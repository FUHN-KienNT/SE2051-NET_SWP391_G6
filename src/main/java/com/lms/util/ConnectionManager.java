package com.lms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionManager {
    private static final DbConfig CONFIG = DbConfig.fromEnvironment();

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL Driver not found: " + e.getMessage());
        }
    }

    private ConnectionManager() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(CONFIG.url(), CONFIG.username(), CONFIG.password());
        } catch (SQLException e) {
            // Nếu sai mật khẩu (SQLState 28P01), tự động thử các mật khẩu phổ biến trong nhóm (123, 123456, postgres)
            if ("28P01".equals(e.getSQLState())) {
                String[] fallbacks = "123".equals(CONFIG.password())
                        ? new String[]{"123456", "postgres", "root", ""}
                        : new String[]{"123", "123456", "postgres", ""};
                for (String altPass : fallbacks) {
                    if (altPass.equals(CONFIG.password())) continue;
                    try {
                        return DriverManager.getConnection(CONFIG.url(), CONFIG.username(), altPass);
                    } catch (SQLException ignored) {
                    }
                }
            }
            throw e;
        }
    }
}
