package com.example.ams.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Luu ma dat lai mat khau vao bang verification_codes hien co
 */
public class PasswordResetDAO extends BaseDAO {

    // Moi tai khoan chi duoc cap toi da hai ma reset trong 24 gio gan nhat
    private static final int MAX_CODES_PER_24_HOURS = 2;

    /**
     * Cap ma reset moi co kiem soat so lan gui
     *
     * Cac phan xu ly trong ham
     * - Khoa theo hash de tranh cap cung ma con han cho nhieu tai khoan; trung tra 0
     * - Khoa tai khoan va kiem tra han muc toi da hai ma trong 24 gio
     * - Kiem tra cooldown 60 giay, ke ca lan gui thu loi; con cho tra -1
     * - Vo hieu ma reset cu, INSERT ma moi va commit, tra ID
     * - Bat ky loi SQL/nghiep vu nao cung rollback truoc khi phat lai loi
     */
    // author: HuyLQ
    public int replaceCode(int userId, String codeHash, int minutes) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                // Xu ly tuan tu cac yeu cau cap cung mot ma sau chu so de tranh trung ma giua cac tai khoan
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT pg_advisory_xact_lock(hashtext(?)::bigint)"
                    )
                ) {
                    statement.setString(1, codeHash);
                    statement.execute();
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM verification_codes WHERE purpose='PASSWORD_RESET' " +
                            "AND code=? AND NOT is_used AND expires_at>clock_timestamp() LIMIT 1"
                    )
                ) {
                    statement.setString(1, codeHash);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            connection.rollback();
                            return 0;
                        }
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM users WHERE user_id=? FOR UPDATE"
                    )
                ) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Account no longer exists");
                        }
                    }
                }
                // Kiem tra han muc sau khi da khoa user de hai yeu cau dong thoi khong cung lay luot cuoi
                // PENDING van duoc cap ma nhu truoc; buoc nay chi gioi han so lan, khong doi status tai khoan
                checkDailyRequestLimit(connection, userId);
                // Khoa tai khoan de bao dam thoi gian cho duoc kiem tra dung khi co yeu cau dong thoi hoac ung dung khoi dong lai
                // Tinh ca lan gui thu that bai de gui lai lien tuc khong bo qua thoi gian cho
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM verification_codes WHERE user_id=? " +
                            "AND purpose IN ('PASSWORD_RESET','PASSWORD_RESET_FAILED') " +
                            "AND created_at>clock_timestamp()-interval '60 seconds' LIMIT 1"
                    )
                ) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            connection.rollback();
                            return -1;
                        }
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE verification_codes SET is_used=true WHERE user_id=? " +
                            "AND purpose='PASSWORD_RESET' AND NOT is_used"
                    )
                ) {
                    statement.setInt(1, userId);
                    statement.executeUpdate();
                }
                int id;
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO verification_codes(user_id,code,purpose,expires_at,created_at) " +
                            "VALUES(?,?,'PASSWORD_RESET',clock_timestamp() + (? * interval '1 minute'),clock_timestamp())",
                        PreparedStatement.RETURN_GENERATED_KEYS
                    )
                ) {
                    statement.setInt(1, userId);
                    statement.setString(2, codeHash);
                    statement.setInt(3, minutes);
                    id = insertData(statement);
                }
                if (id == 0) {
                    throw new SQLException("Reset code was not saved");
                }
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Kiem tra han muc cap ma reset trong 24 gio gan nhat
     *
     * Cac phan xu ly trong ham
     * - Dem PASSWORD_RESET va PASSWORD_RESET_FAILED bang dong ho PostgreSQL
     * - Tinh ca ma da dung/het han/gui loi, khong tinh ma EMAIL_VERIFY
     * - Du hai ma thi nem loi de dung cap ma moi
     */
    // author: HuyLQ
    private void checkDailyRequestLimit(Connection connection, int userId) throws SQLException {
        // Dung cung dong ho PostgreSQL khi tao va dem ma; khong chuyen timestamp qua mui gio Java
        // 24 gio duoc tinh lui tu luc gui yeu cau, khong tu cap lai hai luot chi vi vua qua nua dem
        String sql =
            "SELECT COUNT(*) FROM verification_codes WHERE user_id=? " +
            "AND purpose IN ('PASSWORD_RESET','PASSWORD_RESET_FAILED') " +
            "AND created_at>clock_timestamp()-interval '24 hours'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                // COUNT(*) tra mot dong chua so ma thuoc tai khoan trong khoang thoi gian vua kiem tra
                if (result.next()) {
                    int issuedCodes = result.getInt(1);
                    // Da co hai ma thi dung yeu cau cap them; khong sua status hoac mat khau cua user
                    if (issuedCodes >= MAX_CODES_PER_24_HOURS) {
                        // replaceCode() rollback truoc khi phat lai loi; chua vo hieu ma cu va chua tao/gui ma moi
                        throw new IllegalArgumentException(
                            "You can request a password reset code only twice within 24 hours. Please try again later."
                        );
                    }
                }
            }
        }
    }

    /**
     * Huy ma reset khi gui email that bai
     *
     * Cac phan xu ly trong ham
     * - Danh dau ma da dung va chuyen purpose sang PASSWORD_RESET_FAILED
     */
    // author: HuyLQ
    public void cancelCode(int codeId) throws SQLException {
        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(
                "UPDATE verification_codes SET is_used=true,purpose='PASSWORD_RESET_FAILED' " +
                    "WHERE verification_code_id=? " +
                    "AND purpose='PASSWORD_RESET'"
            )
        ) {
            statement.setInt(1, codeId);
            statement.executeUpdate();
        }
    }

    /**
     * Kiem tra ma reset con dung duoc trong database
     *
     * Cac phan xu ly trong ham
     * - Truy van theo hash, purpose PASSWORD_RESET, chua dung va chua het han
     * - Tra true khi tim thay ban ghi phu hop
     */
    // author: HuyLQ
    public boolean isValid(String codeHash) throws SQLException {
        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM verification_codes WHERE purpose='PASSWORD_RESET' AND code=? " +
                    "AND NOT is_used AND expires_at>clock_timestamp() LIMIT 1"
            )
        ) {
            statement.setString(1, codeHash);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /**
     * Doi mat khau va tieu thu ma reset trong cung giao dich
     *
     * Cac phan xu ly trong ham
     * - Tim ma con han, lay userId va khoa tai khoan
     * - Kiem tra va khoa lai ma de tranh hai yeu cau cung su dung
     * - UPDATE mat khau da bam va vo hieu cac ma reset cua tai khoan
     * - Commit roi tra userId; khong hop le tra null, co loi thi rollback
     */
    // author: HuyLQ
    public Integer consumeCode(String codeHash, String passwordHash) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                int userId;
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT user_id FROM verification_codes WHERE purpose='PASSWORD_RESET' AND code=? " +
                            "AND NOT is_used AND expires_at>clock_timestamp() " +
                            "ORDER BY verification_code_id DESC LIMIT 1"
                    )
                ) {
                    statement.setString(1, codeHash);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return null;
                        }
                        userId = result.getInt(1);
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM users WHERE user_id=? FOR UPDATE"
                    )
                ) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return null;
                        }
                    }
                }
                // Kiem tra lai sau khi khoa tai khoan vi yeu cau dat lai khac co the da su dung ma
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM verification_codes WHERE user_id=? AND purpose='PASSWORD_RESET' " +
                            "AND code=? AND NOT is_used AND expires_at>clock_timestamp() FOR UPDATE"
                    )
                ) {
                    statement.setInt(1, userId);
                    statement.setString(2, codeHash);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return null;
                        }
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET password=?,updated_at=clock_timestamp() WHERE user_id=?"
                    )
                ) {
                    statement.setString(1, passwordHash);
                    statement.setInt(2, userId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return null;
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE verification_codes SET is_used=true WHERE user_id=? " +
                            "AND purpose='PASSWORD_RESET' AND NOT is_used"
                    )
                ) {
                    statement.setInt(1, userId);
                    statement.executeUpdate();
                }
                connection.commit();
                return userId;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
