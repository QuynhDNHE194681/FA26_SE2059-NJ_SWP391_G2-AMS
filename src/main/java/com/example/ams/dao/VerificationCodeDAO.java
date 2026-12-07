/**
 * Truy cap du lieu ma xac minh email cua tai khoan sinh vien
 * <p>
 * Tong quan: save va insertEmailToken luu ma; verifyCode kiem tra ma va kich hoat
 * tai khoan; replaceEmailToken thay ma cu; cac ham phu khoa tai khoan va vo hieu hoa ma
 */
package com.example.ams.dao;

import com.example.ams.entity.VerificationCode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;

// Quan ly ma xac minh email trong bang verification_codes
public class VerificationCodeDAO extends BaseDAO {

    private static final ConcurrentHashMap<Integer, AttemptState> ATTEMPTS = new ConcurrentHashMap<>();

    // Ghi so lan nhap sai va thoi han cua tung ma tren may chu hien tai

    // author: HuyLQ
    private record AttemptState(int count, long expiresAt) {}

    // Bieu dien ket qua kiem tra ma xac minh

    public enum VerifyResult {
        VERIFIED,
        INVALID,
        EXPIRED,
        LOCKED,
        NOT_PENDING,
    }

    /**
     * Luu mot ban ghi ma xac minh
     *
     * Cac phan xu ly trong ham
     * - Gan du lieu Entity vao INSERT, mac dinh is_used la false neu chua co
     * - Thuc thi bang insertData() va tra ID moi
     */
    public int save(VerificationCode code) throws SQLException {
        // author: HuyLQ
        //* HUYLQ THEM *//
        // Dung bang verification_codes hien co cho phuong thuc luu chung
        String query =
            "INSERT INTO verification_codes (user_id, code, purpose, expires_at, is_used, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        //* KET THUC HUYLQ *//
        try (
            Connection conn = getDbConn();
            PreparedStatement ps = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)
        ) {
            ps.setObject(1, code.getUserId());
            ps.setString(2, code.getCode());
            ps.setString(3, code.getPurpose());
            ps.setTimestamp(4, code.getExpiresAt());
            boolean used = false;
            if (code.getIsUsed() != null) {
                used = code.getIsUsed();
            }
            ps.setBoolean(5, used);
            ps.setTimestamp(6, code.getCreatedAt());
            return insertData(ps);
        }
    }

    /**
     * Them ma EMAIL_VERIFY trong giao dich dang mo
     *
     * Cac phan xu ly trong ham
     * - Gan userId, hash va so phut hieu luc
     * - Tinh thoi han bang clock_timestamp() trong PostgreSQL va INSERT ma
     */
    // author: HuyLQ
    public void insertEmailToken(Connection connection, int userId, String hash, int minutes) throws SQLException {
        try (
            PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO verification_codes(user_id,code,purpose,expires_at,created_at) " +
                    "VALUES(?,?,'EMAIL_VERIFY',clock_timestamp() + (? * interval '1 minute'),clock_timestamp())"
            )
        ) {
            statement.setInt(1, userId);
            statement.setString(2, hash);
            statement.setInt(3, minutes);
            statement.executeUpdate();
        }
    }

    /**
     * Kiem tra ma email va kich hoat tai khoan
     *
     * Cac phan xu ly trong ham
     * - Mo giao dich, khoa tai khoan STUDENT dang PENDING
     * - Doc ma moi nhat; kiem tra da dung va thoi han bang dong ho PostgreSQL de tranh lech mui gio
     * - Kiem tra bo dem sai; sai ma thi tang dem, du nam lan lam het han ma
     * - Ma dung: danh dau da dung va cap nhat tai khoan sang ACTIVE
     * - Commit ket qua, don bo dem; loi SQL/nghiep vu thi rollback
     */
    // author: HuyLQ
    public VerifyResult verifyCode(int userId, String code, String hash) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                // Khoa tai khoan dang cho truoc khi doc ma xac minh moi nhat
                if (lockPending(connection, userId) == null) {
                    connection.rollback();
                    return VerifyResult.NOT_PENDING;
                }
                int codeId;
                String storedHash;
                boolean used;
                boolean unexpired;
                long remainingMillis;
                // Xu ly loi lech 7 tieng: PostgreSQL dung UTC, con Java dung Asia/Saigon (UTC+7)
                // Cot expires_at la TIMESTAMP khong chua mui gio; cach cu dung getTimestamp().toInstant()
                // khien Java hieu thoi han theo mui gio may chay, nen ma moi gui co the bi bao het han
                // Cach sua: so sanh expires_at voi clock_timestamp() ngay trong PostgreSQL
                // dung cung dong ho voi luc tao ma; Java chi nhan ket qua boolean unexpired
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT verification_code_id,code,is_used,expires_at>clock_timestamp() AS unexpired, " +
                            "EXTRACT(EPOCH FROM (expires_at-clock_timestamp()))*1000 AS remaining_millis " +
                            "FROM verification_codes " +
                            "WHERE user_id=? AND purpose='EMAIL_VERIFY' " +
                            "ORDER BY verification_code_id DESC LIMIT 1 FOR UPDATE"
                    )
                ) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return VerifyResult.EXPIRED;
                        }
                        codeId = result.getInt("verification_code_id");
                        storedHash = result.getString("code");
                        used = result.getBoolean("is_used");
                        // true: ma con han theo PostgreSQL; khong chuyen timestamp sang mui gio Java
                        unexpired = result.getBoolean("unexpired");
                        // Nhan khoang thoi gian con lai bang mili giay de don bo dem ma khong bi lech mui gio
                        remainingMillis = result.getLong("remaining_millis");
                        if (remainingMillis < 0) {
                            remainingMillis = 0;
                        }
                    }
                }
                // Kiem tra han ma bang cung dong ho va mui gio cua co so du lieu da tao thoi han
                // Ma da dung hoac PostgreSQL xac nhan het han thi tra EXPIRED cho Service va Controller
                if (used || !unexpired) {
                    connection.rollback();
                    return VerifyResult.EXPIRED;
                }
                AttemptState previous = ATTEMPTS.get(codeId);
                if (previous != null && previous.count() >= 5) {
                    expireCode(connection, codeId);
                    connection.commit();
                    return VerifyResult.LOCKED;
                }
                // Chi so sanh khi ma nguoi dung nhap da duoc kiem tra va bam thanh cong
                boolean matches = false;
                if (hash != null) {
                    byte[] storedBytes = storedHash.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
                    byte[] enteredBytes = hash.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
                    matches = java.security.MessageDigest.isEqual(storedBytes, enteredBytes);
                }
                if (!matches) {
                    int count = 1;
                    if (previous != null) {
                        count = previous.count() + 1;
                    }
                    if (count >= 5) {
                        expireCode(connection, codeId);
                    }
                    ATTEMPTS.put(codeId, new AttemptState(count, System.currentTimeMillis() + remainingMillis));
                    // Don bo dem da het han khi bo nho tam tren may chu tang lon
                    if (ATTEMPTS.size() > 1000) {
                        long now = System.currentTimeMillis();
                        for (java.util.Map.Entry<Integer, AttemptState> entry : ATTEMPTS.entrySet()) {
                            if (entry.getValue().expiresAt() < now) {
                                ATTEMPTS.remove(entry.getKey(), entry.getValue());
                            }
                        }
                    }
                    connection.commit();
                    if (count >= 5) {
                        return VerifyResult.LOCKED;
                    } else {
                        return VerifyResult.INVALID;
                    }
                }
                // Danh dau ma da dung va chi kich hoat tai khoan dang cho
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE verification_codes SET is_used=true WHERE verification_code_id=? " +
                            "AND purpose='EMAIL_VERIFY' AND NOT is_used AND expires_at>clock_timestamp()"
                    )
                ) {
                    statement.setInt(1, codeId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return VerifyResult.EXPIRED;
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET status='ACTIVE',updated_at=clock_timestamp() " +
                            "WHERE user_id=? AND status='PENDING' AND role_id IN (SELECT setting_id FROM settings WHERE type='ROLE' AND code='STUDENT')"
                    )
                ) {
                    statement.setInt(1, userId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return VerifyResult.NOT_PENDING;
                    }
                }
                connection.commit();
                ATTEMPTS.remove(codeId);
                return VerifyResult.VERIFIED;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Lam het han ma xac minh email
     *
     * Cac phan xu ly trong ham
     * - UPDATE expires_at theo ID ma, gioi han purpose EMAIL_VERIFY
     */
    // author: HuyLQ
    private void expireCode(Connection connection, int codeId) throws SQLException {
        try (
            PreparedStatement statement = connection.prepareStatement(
                "UPDATE verification_codes SET expires_at=clock_timestamp() " +
                    "WHERE verification_code_id=? AND purpose='EMAIL_VERIFY'"
            )
        ) {
            statement.setInt(1, codeId);
            statement.executeUpdate();
        }
    }

    /**
     * Thay ma email sau khi du thoi gian cho gui lai
     *
     * Cac phan xu ly trong ham
     * - Mo giao dich va khoa tai khoan PENDING
     * - Kiem tra cooldown 60 giay, vo hieu cac ma email cu
     * - Luu ma moi va commit, tra email; neu loi thi rollback
     */
    // author: HuyLQ
    public String replaceEmailToken(int userId, String hash, int minutes) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                String email = lockPending(connection, userId);
                if (email == null) {
                    throw new IllegalArgumentException("This account is no longer pending verification.");
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT 1 FROM verification_codes WHERE user_id=? AND purpose='EMAIL_VERIFY' " +
                            "AND created_at>clock_timestamp()-interval '60 seconds'"
                    )
                ) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            throw new IllegalArgumentException(
                                "Please wait 60 seconds before requesting another email."
                            );
                        }
                    }
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "UPDATE verification_codes SET is_used=true " +
                            "WHERE user_id=? AND purpose='EMAIL_VERIFY' AND NOT is_used"
                    )
                ) {
                    statement.setInt(1, userId);
                    statement.executeUpdate();
                }
                insertEmailToken(connection, userId, hash, minutes);
                connection.commit();
                return email;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Khoa va kiem tra tai khoan dang cho xac minh
     *
     * Cac phan xu ly trong ham
     * - SELECT FOR UPDATE theo userId.
     * - Khong co ban ghi, khong PENDING hoac khong STUDENT thi tra null
     * - Du dieu kien thi tra email cua tai khoan
     */
    // author: HuyLQ
    private String lockPending(Connection connection, int userId) throws SQLException {
        try (
            PreparedStatement statement = connection.prepareStatement(
                "SELECT u.email,u.status,s.code AS role FROM users u JOIN settings s ON s.setting_id=u.role_id WHERE u.user_id=? FOR UPDATE OF u"
            )
        ) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String status = result.getString("status");
                String role = result.getString("role");
                if (!"PENDING".equals(status)) {
                    return null;
                }
                if (!"STUDENT".equals(role)) {
                    return null;
                }
                String email = result.getString("email");
                return email;
            }
        }
    }
}
