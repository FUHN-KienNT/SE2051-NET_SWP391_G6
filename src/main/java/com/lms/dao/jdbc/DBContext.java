package com.lms.dao.jdbc;

import com.lms.util.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class DBContext {
    protected Connection openConnection() throws SQLException {
        return ConnectionManager.getConnection();
    }

    protected Connection getConnection() throws SQLException {
        return ConnectionManager.getConnection();
    }
}
