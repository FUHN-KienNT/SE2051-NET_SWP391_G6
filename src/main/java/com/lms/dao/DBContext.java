package com.lms.dao;

import com.lms.util.ConnectionManager;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Lớp trừu tượng DBContext cung cấp kết nối database cho các lớp DAO trong package com.lms.dao.
 */
public abstract class DBContext {

    /**
     * Mở một kết nối mới tới database.
     * @return Connection đối tượng kết nối JDBC
     * @throws SQLException nếu có lỗi kết nối
     */
    protected Connection openConnection() throws SQLException {
        return ConnectionManager.getConnection();
    }

    /**
     * Alias tương đương openConnection() cho các DAO quen gọi getConnection().
     * @return Connection đối tượng kết nối JDBC
     * @throws SQLException nếu có lỗi kết nối
     */
    protected Connection getConnection() throws SQLException {
        return ConnectionManager.getConnection();
    }
}
