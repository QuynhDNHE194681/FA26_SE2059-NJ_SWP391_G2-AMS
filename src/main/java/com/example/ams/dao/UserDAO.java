/**
 * Truy cap tai khoan nguoi dung phuc vu dang ky, dang nhap va quan ly mat khau
 * <p>
 * Tong quan: cac ham find va exists tra cuu tai khoan; registerStudent luu tai khoan
 * cho cung ma xac minh; save, updatePassword, updateStatus va map xu ly du lieu nguoi dung
 */
package com.example.ams.dao;

import com.example.ams.dto.AdminUserDTO;
import com.example.ams.dto.GoogleAccountDTO;
import com.example.ams.entity.User;
import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserDAO extends BaseDAO {

    // users luu role_id; JOIN settings de tra ten quyen duoi cot ket qua role
    // Cac ham map() va mapAdminUser() doc cot role nay de tao User/DTO

    /**
     * Tim, lien ket hoac tao tai khoan tu danh tinh Google da duoc xac minh
     * Cac phan xu ly trong ham
     * - Khoa theo subject va email de khong tao trung khi callback den dong thoi
     * - Uu tien google_subject da lien ket; sau do tim dung email, khong tim username
     * - Chi lien ket tai khoan ACTIVE; giu nguyen username, mat khau va vai tro
     * - Email moi duoc tao STUDENT ACTIVE voi username va mat khau ngau nhien
     * - Commit khi thanh cong; rollback khi co loi
     */
    // author: HuyLQ
    public User resolveGoogleUser(GoogleAccountDTO profile, String passwordHash) throws SQLException {
        String email = profile.email().toLowerCase(java.util.Locale.ROOT);
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                lockGoogleIdentity(connection, "google:" + profile.googleId());
                // Dung cung khoa email voi registerStudent() de phoi hop ca dang ky thuong
                lockGoogleIdentity(connection, email);
                User user = null;
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE u.google_subject=? FOR UPDATE OF u"
                    )
                ) {
                    statement.setString(1, profile.googleId());
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            user = map(result);
                        }
                    }
                }
                if (user != null) {
                    // Subject la dinh danh on dinh; khong doi email/mat khau neu Google thay ho so
                    connection.commit();
                    return user;
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE lower(u.email)=? FOR UPDATE OF u"
                    )
                ) {
                    statement.setString(1, email);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) {
                            user = map(result);
                            String linkedSubject = result.getString("google_subject");
                            if (linkedSubject != null && !linkedSubject.equals(profile.googleId())) {
                                throw new IllegalArgumentException(
                                    "This email is linked to a different Google account."
                                );
                            }
                            if (result.next()) {
                                throw new IllegalArgumentException(
                                    "Multiple accounts use this email. Please contact the administrator."
                                );
                            }
                        }
                    }
                }
                if (user != null) {
                    if ("ACTIVE".equals(user.getStatus())) {
                        try (
                            PreparedStatement statement = connection.prepareStatement(
                                "UPDATE users SET google_subject=?,updated_at=CURRENT_TIMESTAMP WHERE user_id=?"
                            )
                        ) {
                            statement.setString(1, profile.googleId());
                            statement.setInt(2, user.getId());
                            statement.executeUpdate();
                        }
                    }
                    connection.commit();
                    return user;
                }
                String username = "google" + java.util.UUID.randomUUID().toString().replace("-", "");
                String name = profile.name();
                if (name == null || name.isBlank()) {
                    name = email;
                }
                if (name.length() > 100) {
                    name = name.substring(0, 100);
                }
                try (
                    PreparedStatement statement = connection.prepareStatement(
                        "WITH ins AS (INSERT INTO users(username,email,password,full_name,role_id,status,google_subject) " +
                            "SELECT ?,?,?,?,setting_id,'ACTIVE',? FROM settings WHERE type='ROLE' AND code='STUDENT' RETURNING *) " +
                            "SELECT ins.*, 'STUDENT' AS role FROM ins"
                    )
                ) {
                    statement.setString(1, username);
                    statement.setString(2, email);
                    statement.setString(3, passwordHash);
                    statement.setString(4, name);
                    statement.setString(5, profile.googleId());
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Google account could not be saved");
                        }
                        user = map(result);
                    }
                }
                connection.commit();
                return user;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /** Khoa giao dich theo mot dinh danh de cac yeu cau dong thoi khong tao trung */
    // author: HuyLQ
    private void lockGoogleIdentity(Connection connection, String identity) throws SQLException {
        try (
            PreparedStatement statement = connection.prepareStatement(
                "SELECT pg_advisory_xact_lock(hashtext(?)::bigint)"
            )
        ) {
            statement.setString(1, identity);
            statement.execute();
        }
    }

    public List<AdminUserDTO> findAdminUsers(
        String search,
        String role,
        String status,
        int offset,
        int limit
    ) throws SQLException {
        StringBuilder query = new StringBuilder(
            "SELECT u.user_id, u.username, u.email, u.full_name, s.code AS role, u.status, u.created_at, u.updated_at " +
                "FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE s.type='ROLE'"
        );
        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            query.append(
                " AND (LOWER(u.username) LIKE ? OR LOWER(u.email) LIKE ? " +
                    "OR LOWER(COALESCE(u.full_name, '')) LIKE ?)"
            );
            String pattern = "%" + search.trim().toLowerCase() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (role != null) {
            query.append(" AND UPPER(s.code) = ?");
            parameters.add(role);
        }
        if (status != null) {
            query.append(" AND UPPER(u.status) = ?");
            parameters.add(status);
        }
        query.append(" ORDER BY u.user_id ASC LIMIT ? OFFSET ?");

        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(query.toString())
        ) {
            int index = 1;
            for (Object parameter : parameters) {
                statement.setObject(index++, parameter);
            }
            statement.setInt(index++, limit);
            statement.setInt(index, offset);
            try (ResultSet result = statement.executeQuery()) {
                List<AdminUserDTO> users = new ArrayList<>();
                while (result.next()) {
                    users.add(mapAdminUser(result));
                }
                return users;
            }
        }
    }

    public long countAdminUsers(String search, String role, String status) throws SQLException {
        StringBuilder query = new StringBuilder(
            "SELECT COUNT(*) FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE s.type='ROLE'"
        );
        List<Object> parameters = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            query.append(
                " AND (LOWER(u.username) LIKE ? OR LOWER(u.email) LIKE ? " +
                    "OR LOWER(COALESCE(u.full_name, '')) LIKE ?)"
            );
            String pattern = "%" + search.trim().toLowerCase() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (role != null) {
            query.append(" AND UPPER(s.code) = ?");
            parameters.add(role);
        }
        if (status != null) {
            query.append(" AND UPPER(u.status) = ?");
            parameters.add(status);
        }

        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(query.toString())
        ) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        }
    }

    public AdminUserDTO findAdminUserById(int id) throws SQLException {
        String query =
            "SELECT u.user_id, u.username, u.email, u.full_name, s.code AS role, u.status, u.created_at, u.updated_at " +
            "FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE u.user_id = ?";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapAdminUser(result);
                }
                return null;
            }
        }
    }

    private AdminUserDTO mapAdminUser(ResultSet result) throws SQLException {
        return new AdminUserDTO(
            result.getInt("user_id"),
            result.getString("username"),
            result.getString("email"),
            result.getString("full_name"),
            result.getString("role"),
            result.getString("status"),
            result.getTimestamp("created_at"),
            result.getTimestamp("updated_at")
        );
    }

    /**
     * Tim tai khoan bang username chinh xac
     *
     * Cac phan xu ly trong ham
     * - Mo ket noi, gan username vao PreparedStatement va truy van users
     * - Co ban ghi thi anh xa thanh User, khong co tra null
     */
    // author: HuyLQ
    public User findByUsername(String username) throws SQLException {
        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(
                "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE u.username=?"
            )
        ) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return map(result);
                }
                return null;
            }
        }
    }

    /**
     * Luu sinh vien PENDING va ma xac minh trong cung transaction
     *
     * Cac phan xu ly trong ham
     * - Mo giao dich, khoa theo email de xu ly yeu cau dong thoi
     * - Kiem tra trung username hoac email, bao SQLState 23505 neu trung
     * - INSERT tai khoan STUDENT/PENDING va lay ID
     * - Luu ma xac minh roi commit; co loi thi rollback
     */
    public int registerStudent(User user, String tokenHash, int minutes) throws SQLException {
        try (Connection c = getDbConn()) {
            c.setAutoCommit(false);
            try {
                // Khoa email da chuan hoa de tranh dang ky trung khi co yeu cau dong thoi
                try (PreparedStatement p = c.prepareStatement("SELECT pg_advisory_xact_lock(hashtext(?)::bigint)")) {
                    p.setString(1, user.getEmail());
                    p.execute();
                }
                try (
                    PreparedStatement p = c.prepareStatement(
                        "SELECT 1 FROM users WHERE username=? OR lower(email)=lower(?)"
                    )
                ) {
                    p.setString(1, user.getUsername());
                    p.setString(2, user.getEmail());
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) {
                            throw new SQLException("Duplicate registration", "23505");
                        }
                    }
                }
                int id;
                try (
                    PreparedStatement p = c.prepareStatement(
                        "INSERT INTO users(username,email,password,full_name,role_id,status) " +
                            "SELECT ?,?,?,?,setting_id,'PENDING' FROM settings WHERE type='ROLE' AND code='STUDENT'",
                        Statement.RETURN_GENERATED_KEYS
                    )
                ) {
                    p.setString(1, user.getUsername());
                    p.setString(2, user.getEmail());
                    p.setString(3, user.getPassword());
                    p.setString(4, user.getFullName());
                    id = insertData(p);
                }
                // Luu ma xac minh trong cung giao dich tao tai khoan
                new VerificationCodeDAO().insertEmailToken(c, id, tokenHash, minutes);
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * Tim tai khoan theo username hoac email
     *
     * Cac phan xu ly trong ham
     * - Gan cung dinh danh vao hai tham so truy van
     * - Doc ban ghi thanh User hoac tra null neu khong ton tai
     */
    public User findByUsernameOrEmail(String key) throws SQLException {
        String q =
            "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE u.username=? OR u.email=?";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, key);
            p.setString(2, key);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return map(r);
                }
                return null;
            }
        }
    }

    /**
     * Tim tai khoan theo ID
     *
     * Cac phan xu ly trong ham
     * - Truy van users bang user_id
     * - Co ban ghi tra User; khong co tra null
     */
    public User findById(int id) throws SQLException {
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement(
                "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id WHERE u.user_id=?"
            )
        ) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return map(r);
                }
                return null;
            }
        }
    }

    // Kiem tra ten dang nhap da ton tai hay chua

    public boolean existsUsername(String u) throws SQLException {
        return exists("SELECT 1 FROM users WHERE username=?", u);
    }

    /** Lay danh sach nguoi dung dang ACTIVE theo vai tro de hien thi danh sach chon giang vien cho lop */
    public List<User> findActiveByRole(String role) throws SQLException {
        String q =
            "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id " +
            "WHERE s.code=? AND s.type='ROLE' AND u.status='ACTIVE' ORDER BY u.full_name";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, role.toUpperCase());
            try (ResultSet r = p.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (r.next()) list.add(map(r));
                return list;
            }
        }
    }

    // Kiem tra email da ton tai hay chua

    public boolean existsEmail(String e) throws SQLException {
        return exists("SELECT 1 FROM users WHERE email=?", e);
    }

    // Chay truy van ton tai voi mot tham so va tra ve ket qua

    private boolean exists(String q, String v) throws SQLException {
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, v);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    // Them tai khoan nguoi dung va tra ve ID vua tao

    public int save(User u) throws SQLException {
        String q =
            "INSERT INTO users(username,email,password,full_name,role_id,status,created_at,updated_at) " +
            "SELECT ?,?,?,?,setting_id,?,?,? FROM settings WHERE type='ROLE' AND code=?";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, u.getUsername());
            p.setString(2, u.getEmail());
            p.setString(3, u.getPassword());
            p.setString(4, u.getFullName());
            p.setString(5, u.getStatus());
            p.setTimestamp(6, u.getCreatedAt());
            p.setTimestamp(7, u.getUpdatedAt());
            p.setString(8, u.getRole());
            return insertData(p);
        }
    }

    public int createAdminUser(User user) throws SQLException {
        String query =
            "INSERT INTO users(username,email,password,full_name,role_id,status) " +
            "SELECT ?,?,?,?,setting_id,'ACTIVE' FROM settings WHERE type='ROLE' AND code=?";
        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getFullName());
            statement.setString(5, user.getRole());
            return insertData(statement);
        }
    }

    /**
     * Cap nhat mat khau da bam cua tai khoan
     *
     * Cac phan xu ly trong ham
     * - Gan hash va userId vao cau UPDATE
     * - Thuc thi va tu dong ket noi, statement
     */
    public void updatePassword(int id, String hash) throws SQLException {
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement("UPDATE users SET password=? WHERE user_id=?")
        ) {
            p.setString(1, hash);
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    /**
     * Chi doi mat khau neu gia tri cu chua bi mot yeu cau khac thay doi va tai khoan van ACTIVE
     * AuthService.java.changePassword() --> users --> AuthService.java (da luu hay chua)
     */
    // author: HuyLQ
    public boolean updatePasswordIfCurrent(int id, String currentHash, String newHash) throws SQLException {
        String sql =
            "UPDATE users SET password=?,updated_at=clock_timestamp() WHERE user_id=? AND password=? AND status='ACTIVE'";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newHash);
            statement.setInt(2, id);
            statement.setString(3, currentHash);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Cap nhat BCrypt khi mat khau cu van chua bi thay doi
     *
     * Cac phan xu ly trong ham
     * - UPDATE theo ca userId va gia tri mat khau cu, cap nhat thoi gian sua
     * - Tra true khi dung mot dong duoc cap nhat; nguoc lai tra false
     */
    // author: HuyLQ
    public boolean upgradeLegacyPassword(int id, String oldPassword, String passwordHash) throws SQLException {
        String query = "UPDATE users SET password=?,updated_at=clock_timestamp() WHERE user_id=? AND password=?";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, passwordHash);
            statement.setInt(2, id);
            statement.setString(3, oldPassword);
            int updatedRows = statement.executeUpdate();
            return updatedRows == 1;
        }
    }

    // Cap nhat trang thai tai khoan theo ID

    public void updateStatus(int id, String status) throws SQLException {
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement("UPDATE users SET status=? WHERE user_id=?")
        ) {
            p.setString(1, status);
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    public boolean updateAdminUserStatus(int id, String status) throws SQLException {
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement(
                "UPDATE users SET status=?, updated_at=CURRENT_TIMESTAMP " +
                    "WHERE user_id=? AND " +
                    "((?='INACTIVE' AND UPPER(status)='ACTIVE') OR " +
                    "(?='ACTIVE' AND UPPER(status)='INACTIVE'))"
            )
        ) {
            p.setString(1, status);
            p.setInt(2, id);
            p.setString(3, status);
            p.setString(4, status);
            return p.executeUpdate() == 1;
        }
    }

    public boolean updateAdminUser(
        int id,
        String username,
        String email,
        String fullName,
        String role
    ) throws SQLException {
        return updateAdminUser(id, username, email, fullName, role, null);
    }

    public boolean updateAdminUser(
        int id,
        String username,
        String email,
        String fullName,
        String role,
        String passwordHash
    ) throws SQLException {
        String query =
            "UPDATE users SET username=?, email=?, full_name=?, role_id=(SELECT setting_id FROM settings WHERE type='ROLE' AND code=?), " +
            "password=COALESCE(?, password), updated_at=CURRENT_TIMESTAMP WHERE user_id=?";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            statement.setString(2, email);
            statement.setString(3, fullName);
            statement.setString(4, role);
            statement.setString(5, passwordHash);
            statement.setInt(6, id);
            return statement.executeUpdate() == 1;
        }
    }

    /** Chi sua ho ten; cac truong dinh danh va quyen duoc giu nguyen o phia database */
    // author: HuyLQ
    public boolean updateFullName(int id, String fullName) throws SQLException {
        String query = "UPDATE users SET full_name=?,updated_at=clock_timestamp() WHERE user_id=? AND status='ACTIVE'";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, fullName);
            statement.setInt(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateProfile(int id, String fullName, String email) throws SQLException {
        String query = "UPDATE users SET full_name=?, email=?, updated_at=CURRENT_TIMESTAMP WHERE user_id=?";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setInt(3, id);
            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Tìm batch nhiều tài khoản theo danh sách usernames VÀ emails trong một query duy nhất.
     * Trả về Map với key là username (lowercase) hoặc email (lowercase), value là User.
     * Dùng để tối ưu import Excel: thay thế N lần gọi findByUsernameOrEmail bằng 1 query batch.
     *
     * @author QuynhDNHE194681
     */
    public Map<String, User> findByUsernamesOrEmails(
        Collection<String> usernames,
        Collection<String> emails
    ) throws SQLException {
        if ((usernames == null || usernames.isEmpty()) && (emails == null || emails.isEmpty())) {
            return new HashMap<>();
        }

        // Tạo placeholders: WHERE username = ANY(?) OR lower(email) = ANY(?)
        // Dùng PostgreSQL Array để truyền danh sách
        String q =
            "SELECT u.*, s.code AS role FROM users u JOIN settings s ON s.setting_id = u.role_id " +
            "WHERE s.type='ROLE' AND (u.username = ANY(?) OR lower(u.email) = ANY(?))";

        Map<String, User> result = new HashMap<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(q)) {
            String[] uArr = usernames != null ? usernames.toArray(new String[0]) : new String[0];
            String[] eArr =
                emails != null ? emails.stream().map(String::toLowerCase).toArray(String[]::new) : new String[0];
            Array uSql = c.createArrayOf("text", uArr);
            Array eSql = c.createArrayOf("text", eArr);
            p.setArray(1, uSql);
            p.setArray(2, eSql);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    User u = map(r);
                    // Index theo cả username và email để tra cứu nhanh
                    if (u.getUsername() != null) result.put(u.getUsername().toLowerCase(), u);
                    if (u.getEmail() != null) result.put(u.getEmail().toLowerCase(), u);
                }
            }
        }
        return result;
    }

    public boolean existsEmailExceptUser(String email, int userId) throws SQLException {
        String query = "SELECT 1 FROM users WHERE LOWER(email)=LOWER(?) AND user_id != ?";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(query)) {
            p.setString(1, email);
            p.setInt(2, userId);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    /**
     * Anh xa ban ghi users sang doi tuong User
     *
     * Cac phan xu ly trong ham
     * - Tao User va doc ID, dinh danh, mat khau, ho ten, vai tro, trang thai
     * - Doc thoi gian tao/cap nhat roi tra doi tuong
     */
    private User map(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getInt("user_id"));
        u.setUsername(r.getString("username"));
        u.setEmail(r.getString("email"));
        u.setPassword(r.getString("password"));
        u.setFullName(r.getString("full_name"));
        u.setRole(r.getString("role"));
        u.setStatus(r.getString("status"));
        u.setCreatedAt(r.getTimestamp("created_at"));
        u.setUpdatedAt(r.getTimestamp("updated_at"));
        return u;
    }
}
