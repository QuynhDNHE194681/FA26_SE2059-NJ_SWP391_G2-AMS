package com.example.ams.dao;

import com.example.ams.dto.ClassStudentDTO;
import com.example.ams.entity.ClassStudent;
import com.example.ams.entity.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object quản lý dữ liệu sinh viên trong lớp học (class_students).
 * 
 * @author QuynhDNHE194681
 */
public class StudentDAO extends BaseDAO {

    /**
     * Tìm người dùng có vai trò STUDENT theo tên đăng nhập.
     * 
     * @author QuynhDNHE194681
     */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT u.*, r.code AS role_name FROM users u " +
                "JOIN settings r ON r.setting_id = u.role_id " +
                "WHERE u.username = ? AND r.type = 'ROLE' AND (r.code = 'STUDENT' OR r.name = 'STUDENT')";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                User u = new User();
                u.setId(r.getInt("user_id"));
                u.setUsername(r.getString("username"));
                u.setEmail(r.getString("email"));
                u.setFullName(r.getString("full_name"));
                u.setRole(r.getString("role_name"));
                u.setStatus(r.getString("status"));
                return u;
            }
        }
    }

    /**
     * Lấy danh sách các tài khoản sinh viên đã đăng ký vào một lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public List<User> findByClass(int classId) throws SQLException {
        String q = "SELECT u.*, r.code AS role_name FROM users u " +
                "JOIN class_students cs ON cs.user_id = u.user_id " +
                "LEFT JOIN settings r ON r.setting_id = u.role_id " +
                "WHERE cs.class_id = ? ORDER BY u.username";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                List<User> l = new ArrayList<>();
                while (r.next()) {
                    User u = new User();
                    u.setId(r.getInt("user_id"));
                    u.setUsername(r.getString("username"));
                    u.setEmail(r.getString("email"));
                    u.setFullName(r.getString("full_name"));
                    u.setRole(r.getString("role_name"));
                    u.setStatus(r.getString("status"));
                    l.add(u);
                }
                return l;
            }
        }
    }

    /**
     * Lấy danh sách ClassStudentDTO của một lớp kèm bộ lọc tìm kiếm theo tên, username hoặc email.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassStudentDTO> findClassStudents(int classId, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT cs.class_id, cs.user_id AS student_id, cs.status AS enrollment_status, " +
                "u.username, u.full_name, u.email, u.status AS user_status " +
                "FROM class_students cs " +
                "JOIN users u ON u.user_id = cs.user_id " +
                "WHERE cs.class_id = ? ");

        List<Object> params = new ArrayList<>();
        params.add(classId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(u.username) LIKE ? OR LOWER(u.full_name) LIKE ? OR LOWER(u.email) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("ORDER BY u.username");

        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                p.setObject(i + 1, params.get(i));
            }
            try (ResultSet r = p.executeQuery()) {
                List<ClassStudentDTO> list = new ArrayList<>();
                while (r.next()) {
                    int studentId = r.getInt("student_id");
                    ClassStudentDTO dto = new ClassStudentDTO(
                            studentId, // gán classStudentId = studentId để tương thích JSP
                            r.getInt("class_id"),
                            studentId,
                            r.getString("username"),
                            r.getString("full_name"),
                            r.getString("email"),
                            r.getString("enrollment_status"),
                            r.getString("user_status")
                    );
                    list.add(dto);
                }
                return list;
            }
        }
    }

    /**
     * Lấy thông tin ClassStudentDTO chi tiết của một sinh viên cụ thể trong một lớp.
     * 
     * @author QuynhDNHE194681
     */
    public ClassStudentDTO findClassStudentDTO(int classId, int studentId) throws SQLException {
        String sql = "SELECT cs.class_id, cs.user_id AS student_id, cs.status AS enrollment_status, cs.note, " +
                "u.username, u.full_name, u.email, u.status AS user_status " +
                "FROM class_students cs " +
                "JOIN users u ON u.user_id = cs.user_id " +
                "WHERE cs.class_id = ? AND cs.user_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                return new ClassStudentDTO(
                        studentId,
                        r.getInt("class_id"),
                        studentId,
                        r.getString("username"),
                        r.getString("full_name"),
                        r.getString("email"),
                        r.getString("enrollment_status"),
                        r.getString("user_status"),
                        r.getString("note")
                );
            }
        }
    }

    /**
     * Lấy tất cả bản ghi ghi danh của một lớp học trong 1 query duy nhất.
     * Trả về Map<userId, enrollmentStatus> để tra cứu O(1) thay vì N lần findByClassAndStudent.
     * Dùng để tối ưu import Excel.
     *
     * @author QuynhDNHE194681
     */
    public Map<Integer, String> findEnrolledByClass(int classId) throws SQLException {
        String sql = "SELECT user_id, status FROM class_students WHERE class_id = ?";
        Map<Integer, String> result = new HashMap<>();
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    result.put(r.getInt("user_id"), r.getString("status"));
                }
            }
        }
        return result;
    }

    /**
     * Ghi danh hàng loạt sinh viên vào lớp học bằng batch INSERT.
     * Nếu sinh viên đã được ghi danh thì cập nhật status = ACTIVE (ON CONFLICT DO UPDATE).
     * Hiệu quả hơn nhiều so với N lần save() đơn lẻ.
     *
     * @author QuynhDNHE194681
     */
    public int batchEnroll(int classId, List<Integer> userIds) throws SQLException {
        if (userIds == null || userIds.isEmpty()) return 0;
        String sql = "INSERT INTO class_students(class_id, user_id, status) VALUES (?, ?, 'ACTIVE') "
                + "ON CONFLICT (class_id, user_id) DO UPDATE SET status = 'ACTIVE', updated_at = CURRENT_TIMESTAMP";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            for (int uid : userIds) {
                p.setInt(1, classId);
                p.setInt(2, uid);
                p.addBatch();
            }
            int[] counts = p.executeBatch();
            int total = 0;
            for (int ct : counts) {
                if (ct >= 0) total += ct;
            }
            return total;
        }
    }

    /**
     * Tìm bản ghi tham gia lớp (ClassStudent) theo classId và studentId (user_id).
     * 
     * @author QuynhDNHE194681
     */
    public ClassStudent findByClassAndStudent(int classId, int studentId) throws SQLException {
        String q = "SELECT class_id, user_id, status FROM class_students WHERE class_id = ? AND user_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                ClassStudent x = new ClassStudent();
                x.setClassStudentId(r.getInt("user_id"));
                x.setClassId(r.getInt("class_id"));
                x.setStudentId(r.getInt("user_id"));
                x.setStatus(r.getString("status"));
                return x;
            }
        }
    }

    /**
     * Lưu thông tin ghi danh sinh viên vào lớp học (hoặc cập nhật nếu đã tồn tại).
     * 
     * @author QuynhDNHE194681
     */
    public int save(ClassStudent x) throws SQLException {
        String q = "INSERT INTO class_students(class_id, user_id, status) VALUES (?, ?, ?) " +
                "ON CONFLICT (class_id, user_id) DO UPDATE SET status = EXCLUDED.status, updated_at = CURRENT_TIMESTAMP";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, x.getClassId());
            p.setInt(2, x.getStudentId());
            p.setString(3, x.getStatus() != null ? x.getStatus() : "ACTIVE");
            p.executeUpdate();
            return x.getStudentId();
        }
    }

    /**
     * Cập nhật trạng thái tham gia (ACTIVE / INACTIVE) theo classId và studentId.
     * 
     * @author QuynhDNHE194681
     */
    public void updateStatus(int classId, int studentId, String status) throws SQLException {
        String sql = "UPDATE class_students SET status = ? WHERE class_id = ? AND user_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status);
            p.setInt(2, classId);
            p.setInt(3, studentId);
            p.executeUpdate();
        }
    }

    /**
     * Cập nhật ghi chú của sinh viên trong lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public void updateNote(int classId, int studentId, String note) throws SQLException {
        String sql = "UPDATE class_students SET note = ?, updated_at = CURRENT_TIMESTAMP WHERE class_id = ? AND user_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, note);
            p.setInt(2, classId);
            p.setInt(3, studentId);
            p.executeUpdate();
        }
    }

    /**
     * Xóa sinh viên khỏi lớp học theo classId và studentId.
     * 
     * @author QuynhDNHE194681
     */
    public void delete(int classId, int studentId) throws SQLException {
        String sql = "DELETE FROM class_students WHERE class_id = ? AND user_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            p.executeUpdate();
        }
    }
}
