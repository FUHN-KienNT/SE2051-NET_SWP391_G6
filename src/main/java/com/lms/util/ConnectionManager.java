package com.lms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionManager {
    private static final DbConfig CONFIG = DbConfig.fromEnvironment();

    private ConnectionManager() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONFIG.url(), CONFIG.username(), CONFIG.password());
    }
}
