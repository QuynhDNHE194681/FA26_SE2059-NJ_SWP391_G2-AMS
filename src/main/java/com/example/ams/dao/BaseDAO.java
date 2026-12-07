package com.example.ams.dao;

import com.example.ams.util.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class BaseDAO {

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Kết nối PostgreSQL bằng cấu hình trong application.properties.
     */
    // Nguồn dữ liệu và nơi nhận kết quả truy cập cơ sở dữ liệu.
    //UserDAO.java-->
    //VerificationCodeDAO.java-->
    //PasswordResetDAO.java-->
    //--> AppConfig.java (application.properties)
    //--> PostgreSQL
    //--> các DAO gọi hàm (Connection)
    protected Connection getDbConn() throws SQLException {
        return DriverManager.getConnection(
            AppConfig.get("db.url"),
            AppConfig.get("db.username"),
            AppConfig.get("db.password")
        );
    }

    /**
     * Thực thi câu lệnh INSERT và trả về ID vừa được tạo.
     */
    // Nguồn dữ liệu và nơi nhận kết quả truy cập cơ sở dữ liệu.
    //UserDAO.java-->
    //PasswordResetDAO.java (PreparedStatement)-->
    //--> PostgreSQL
    //--> các DAO gọi hàm (ID vừa tạo)
    protected int insertData(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();

        try (ResultSet keys = ps.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    /**
     * Đóng tài nguyên an toàn.
     */
    protected void close(AutoCloseable... xs) {
        for (AutoCloseable x : xs) {
            try {
                if (x != null) {
                    x.close();
                }
            } catch (Exception ignored) {}
        }
    }
}
