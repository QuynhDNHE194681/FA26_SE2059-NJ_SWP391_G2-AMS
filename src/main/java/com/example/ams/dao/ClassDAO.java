package com.example.ams.dao;

import com.example.ams.entity.ClassEntity;
import com.example.ams.entity.Subject;
import com.example.ams.dto.ClassSubjectDTO;
import com.example.ams.dto.StudentClassGroupDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object quản lý dữ liệu lớp học, môn học và phân công giảng viên (classes, class_subjects).
 * 
 * @author QuynhDNHE194681
 */
public class ClassDAO extends BaseDAO {

    /**
     * Tự động đồng bộ trạng thái COMPLETED cho các lớp học có học kỳ đã kết thúc hoặc hoàn thành.
     * Ràng buộc: Lớp chỉ hoàn thành khi Học kỳ tương ứng đã hoàn thành hoặc quá hạn ngày kết thúc.
     * 
     * @author QuynhDNHE194681
     */
    public void syncCompletedClassStatus() {
        String sql = "UPDATE classes c " +
                "SET status = 'COMPLETED', updated_at = CURRENT_TIMESTAMP " +
                "FROM settings sem " +
                "WHERE sem.setting_id = c.semester_id " +
                "  AND sem.type = 'SEMESTER' " +
                "  AND (UPPER(sem.status) IN ('COMPLETED', 'CLOSED', 'ARCHIVED') OR (sem.end_date IS NOT NULL AND sem.end_date < CURRENT_DATE)) " +
                "  AND UPPER(c.status) <> 'COMPLETED'";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Lấy các lớp sinh viên đang tham gia cùng nhóm đang hoạt động (nếu đã được xếp nhóm).
     * 
     * @author QuynhDNHE194681
     */
    public List<StudentClassGroupDTO> findStudentClassGroups(int studentId) throws SQLException {
        List<StudentClassGroupDTO> memberships = new ArrayList<>();
        String sql = "SELECT c.class_id, c.class_code, c.class_name, g.group_name " +
                "FROM class_students cs " +
                "JOIN classes c ON c.class_id = cs.class_id " +
                "LEFT JOIN group_students gs ON gs.user_id = cs.user_id AND UPPER(gs.status) = 'ACTIVE' " +
                "LEFT JOIN groups g ON g.group_id = gs.group_id AND g.class_id = c.class_id " +
                "WHERE cs.user_id = ? AND UPPER(cs.status) = 'ACTIVE' " +
                "ORDER BY c.class_code, g.group_name";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StudentClassGroupDTO item = new StudentClassGroupDTO();
                    item.setClassId(rs.getInt("class_id"));
                    item.setClassCode(rs.getString("class_code"));
                    item.setClassName(rs.getString("class_name"));
                    item.setGroupName(rs.getString("group_name"));
                    memberships.add(item);
                }
            }
        }
        return memberships;
    }

    /**
     * Kiểm tra xem giảng viên có được phân công giảng dạy môn nào trong lớp hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isTeacherAssignedToClass(int classId, int teacherId) {
        String sql = "SELECT 1 FROM class_subjects WHERE class_id = ? AND teacher_id = ? LIMIT 1";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy danh sách các môn học cùng giảng viên phụ trách của một lớp.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassSubjectDTO> findClassSubjects(int classId) {
        List<ClassSubjectDTO> list = new ArrayList<>();
        String sql = "SELECT cs.class_id, cs.subject_id, cs.teacher_id, cs.status, " +
                "sub.code AS subject_code, sub.name AS subject_name, " +
                "u.full_name AS teacher_name, u.email AS teacher_email " +
                "FROM class_subjects cs " +
                "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                "WHERE cs.class_id = ? " +
                "ORDER BY sub.code ASC";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClassSubjectDTO dto = new ClassSubjectDTO();
                    dto.setClassId(rs.getInt("class_id"));
                    dto.setSubjectId(rs.getInt("subject_id"));
                    dto.setTeacherId(rs.getInt("teacher_id"));
                    dto.setStatus(rs.getString("status"));
                    dto.setSubjectCode(rs.getString("subject_code"));
                    dto.setSubjectName(rs.getString("subject_name"));
                    dto.setTeacherName(rs.getString("teacher_name"));
                    dto.setTeacherEmail(rs.getString("teacher_email"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Giảng viên xem danh sách lớp được phân công thông qua bảng class_subjects kèm các bộ lọc.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByTeacherWithFilter(int teacherId, String keyword, String status, Integer semesterId) {
        List<ClassEntity> classes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                        +
                        "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                        "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                        "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id AND a.teacher_id = ?) AS assignment_count, "
                        +
                        "sem.name AS semester_name, " +
                        "sub.code AS subject_code, " +
                        "sub.name AS subject_name, " +
                        "u.full_name AS teacher_name, " +
                        "cs.teacher_id, " +
                        "cs.subject_id " +
                        "FROM classes c " +
                        "JOIN class_subjects cs ON cs.class_id = c.class_id AND cs.teacher_id = ? " +
                        "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                        "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                        "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                        "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        params.add(teacherId);
        params.add(teacherId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(c.class_code) LIKE ? OR LOWER(c.class_name) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
        }

        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND UPPER(c.status) = ? ");
            params.add(status.trim().toUpperCase());
        }

        if (semesterId != null && semesterId > 0) {
            sql.append("AND c.semester_id = ? ");
            params.add(semesterId);
        }

        sql.append("ORDER BY c.created_at DESC");

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ClassEntity entity = mapResultSet(rs);
                    classes.add(entity);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    /**
     * Giảng viên xem danh sách lớp kèm bộ lọc từ khóa và trạng thái.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByTeacherWithFilter(int teacherId, String keyword, String status) {
        return findByTeacherWithFilter(teacherId, keyword, status, null);
    }

    /**
     * Giảng viên xem toàn bộ danh sách lớp được phân công.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByTeacher(int teacherId) {
        return findByTeacherWithFilter(teacherId, null, null, null);
    }

    /**
     * Expert & Admin xem toàn bộ lớp học với bộ lọc tùy chọn.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAllWithFilter(String keyword, String status, Integer subjectId, Integer teacherId,
            Integer semesterId) {
        List<ClassEntity> classes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                        +
                        "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                        "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                        "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id) AS assignment_count, " +
                        "sem.name AS semester_name, " +
                        "sub.code AS subject_code, " +
                        "sub.name AS subject_name, " +
                        "u.full_name AS teacher_name, " +
                        "cs.teacher_id, " +
                        "cs.subject_id " +
                        "FROM classes c " +
                        "LEFT JOIN class_subjects cs ON cs.class_id = c.class_id " +
                        "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                        "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                        "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                        "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(c.class_code) LIKE ? OR LOWER(c.class_name) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND UPPER(c.status) = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (subjectId != null && subjectId > 0) {
            sql.append("AND cs.subject_id = ? ");
            params.add(subjectId);
        }
        if (teacherId != null && teacherId > 0) {
            sql.append("AND cs.teacher_id = ? ");
            params.add(teacherId);
        }
        if (semesterId != null && semesterId > 0) {
            sql.append("AND c.semester_id = ? ");
            params.add(semesterId);
        }
        sql.append("ORDER BY c.created_at DESC");

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<Integer, ClassEntity> map = new LinkedHashMap<>();
                while (rs.next()) {
                    int cId = rs.getInt("class_id");
                    ClassEntity cls = map.get(cId);
                    if (cls == null) {
                        cls = mapResultSet(rs);
                        map.put(cId, cls);
                    }
                    int sId = rs.getInt("subject_id");
                    if (sId > 0) {
                        ClassSubjectDTO dto = new ClassSubjectDTO();
                        dto.setClassId(cId);
                        dto.setSubjectId(sId);
                        dto.setSubjectCode(rs.getString("subject_code"));
                        dto.setSubjectName(rs.getString("subject_name"));
                        dto.setTeacherId(rs.getInt("teacher_id"));
                        dto.setTeacherName(rs.getString("teacher_name"));
                        cls.getSubjectList().add(dto);
                    }
                }
                classes.addAll(map.values());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    /**
     * Lấy danh sách lớp kèm bộ lọc không phân biệt học kỳ.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAllWithFilter(String keyword, String status, Integer subjectId, Integer teacherId) {
        return findAllWithFilter(keyword, status, subjectId, teacherId, null);
    }

    /**
     * Lấy toàn bộ danh sách lớp học.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findAll() {
        return findAllWithFilter(null, null, null, null, null);
    }

    /**
     * Expert chỉ xem các lớp thuộc các môn học mà mình được phân công phụ trách trong subject_experts.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByExpertWithFilter(int expertId, String keyword, String status, Integer subjectId,
            Integer teacherId, Integer semesterId) {
        List<ClassEntity> classes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                        +
                        "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                        "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                        "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id) AS assignment_count, " +
                        "sem.name AS semester_name, " +
                        "sub.code AS subject_code, " +
                        "sub.name AS subject_name, " +
                        "u.full_name AS teacher_name, " +
                        "cs.teacher_id, " +
                        "cs.subject_id " +
                        "FROM classes c " +
                        "JOIN class_subjects cs ON cs.class_id = c.class_id " +
                        "JOIN subject_experts se ON se.subject_id = cs.subject_id AND se.user_id = ? " +
                        "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                        "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                        "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                        "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        params.add(expertId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(c.class_code) LIKE ? OR LOWER(c.class_name) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND UPPER(c.status) = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (subjectId != null && subjectId > 0) {
            sql.append("AND cs.subject_id = ? ");
            params.add(subjectId);
        }
        if (teacherId != null && teacherId > 0) {
            sql.append("AND cs.teacher_id = ? ");
            params.add(teacherId);
        }
        if (semesterId != null && semesterId > 0) {
            sql.append("AND c.semester_id = ? ");
            params.add(semesterId);
        }
        sql.append("ORDER BY c.created_at DESC");

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<Integer, ClassEntity> map = new LinkedHashMap<>();
                while (rs.next()) {
                    int cId = rs.getInt("class_id");
                    ClassEntity cls = map.get(cId);
                    if (cls == null) {
                        cls = mapResultSet(rs);
                        map.put(cId, cls);
                    }
                    int sId = rs.getInt("subject_id");
                    if (sId > 0) {
                        ClassSubjectDTO dto = new ClassSubjectDTO();
                        dto.setClassId(cId);
                        dto.setSubjectId(sId);
                        dto.setSubjectCode(rs.getString("subject_code"));
                        dto.setSubjectName(rs.getString("subject_name"));
                        dto.setTeacherId(rs.getInt("teacher_id"));
                        dto.setTeacherName(rs.getString("teacher_name"));
                        cls.getSubjectList().add(dto);
                    }
                }
                classes.addAll(map.values());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    /**
     * Lấy toàn bộ danh sách lớp thuộc các môn do Expert phụ trách.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByExpert(int expertId) {
        return findByExpertWithFilter(expertId, null, null, null, null, null);
    }

    /**
     * Kiểm tra xem Expert có được phân công phụ trách bất kỳ môn nào trong lớp hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isExpertAssignedToClass(int classId, int expertId) {
        String sql = "SELECT 1 FROM class_subjects cs " +
                "JOIN subject_experts se ON se.subject_id = cs.subject_id " +
                "WHERE cs.class_id = ? AND se.user_id = ? LIMIT 1";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, expertId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy danh sách các môn học ACTIVE mà Expert được phân công trong subject_experts.
     * 
     * @author QuynhDNHE194681
     */
    public List<Subject> findActiveSubjectsByExpert(int expertId) {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT s.setting_id AS id, s.code AS subject_code, s.name AS subject_name, " +
                "s.category, s.credit, s.status " +
                "FROM settings s " +
                "JOIN subject_experts se ON se.subject_id = s.setting_id " +
                "WHERE se.user_id = ? AND s.type = 'SUBJECT' AND UPPER(s.status) = 'ACTIVE' " +
                "ORDER BY s.code ASC";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expertId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Subject sub = new Subject();
                    sub.setId(rs.getInt("id"));
                    sub.setSubjectCode(rs.getString("subject_code"));
                    sub.setSubjectName(rs.getString("subject_name"));
                    sub.setCategory(rs.getString("category"));
                    sub.setCredit(rs.getInt("credit"));
                    list.add(sub);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Sinh viên xem danh sách lớp mình tham gia; chỉ đọc dữ liệu.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByStudentWithFilter(int studentId, String keyword, String status, Integer semesterId) {
        List<ClassEntity> classes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                        +
                        "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                        "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                        "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id) AS assignment_count, " +
                        "sem.name AS semester_name, " +
                        "sub.code AS subject_code, " +
                        "sub.name AS subject_name, " +
                        "u.full_name AS teacher_name, " +
                        "cs.teacher_id, " +
                        "cs.subject_id " +
                        "FROM classes c " +
                        "JOIN class_students stu ON stu.class_id = c.class_id AND stu.user_id = ? " +
                        "LEFT JOIN class_subjects cs ON cs.class_id = c.class_id " +
                        "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                        "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                        "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                        "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        params.add(studentId);

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(c.class_code) LIKE ? OR LOWER(c.class_name) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            params.add(kw);
            params.add(kw);
        }

        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim())) {
            sql.append("AND UPPER(c.status) = ? ");
            params.add(status.trim().toUpperCase());
        }

        if (semesterId != null && semesterId > 0) {
            sql.append("AND c.semester_id = ? ");
            params.add(semesterId);
        }

        sql.append("ORDER BY c.created_at DESC");

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                Map<Integer, ClassEntity> map = new LinkedHashMap<>();
                while (rs.next()) {
                    int cId = rs.getInt("class_id");
                    ClassEntity cls = map.get(cId);
                    if (cls == null) {
                        cls = mapResultSet(rs);
                        map.put(cId, cls);
                    }
                    int sId = rs.getInt("subject_id");
                    if (sId > 0) {
                        ClassSubjectDTO dto = new ClassSubjectDTO();
                        dto.setClassId(cId);
                        dto.setSubjectId(sId);
                        dto.setSubjectCode(rs.getString("subject_code"));
                        dto.setSubjectName(rs.getString("subject_name"));
                        dto.setTeacherId(rs.getInt("teacher_id"));
                        dto.setTeacherName(rs.getString("teacher_name"));
                        cls.getSubjectList().add(dto);
                    }
                }
                classes.addAll(map.values());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    /**
     * Sinh viên xem danh sách lớp kèm bộ lọc từ khóa và trạng thái.
     * 
     * @author QuynhDNHE194681
     */
    public List<ClassEntity> findByStudentWithFilter(int studentId, String keyword, String status) {
        return findByStudentWithFilter(studentId, keyword, status, null);
    }

    /**
     * Kiểm tra xem sinh viên có đăng ký tham gia lớp học hay không.
     * 
     * @author QuynhDNHE194681
     */
    public boolean isStudentEnrolled(int classId, int studentId) {
        String sql = "SELECT 1 FROM class_students WHERE class_id = ? AND user_id = ?";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            pstmt.setInt(2, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Tìm thông tin lớp học theo classId.
     * 
     * @author QuynhDNHE194681
     */
    public ClassEntity findById(int classId) {
        String sql = "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                +
                "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id) AS assignment_count, " +
                "sem.name AS semester_name, " +
                "sub.code AS subject_code, " +
                "sub.name AS subject_name, " +
                "u.full_name AS teacher_name, " +
                "cs.teacher_id, " +
                "cs.subject_id " +
                "FROM classes c " +
                "LEFT JOIN class_subjects cs ON cs.class_id = c.class_id " +
                "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                "WHERE c.class_id = ? LIMIT 1";

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ClassEntity entity = mapResultSet(rs);
                    entity.setSubjectList(findClassSubjects(classId));
                    return entity;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tìm lớp theo classId và teacherId.
     * 
     * @author QuynhDNHE194681
     */
    public ClassEntity findById(int classId, int teacherId) {
        String sql = "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                +
                "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id AND a.teacher_id = ?) AS assignment_count, "
                +
                "sem.name AS semester_name, " +
                "sub.code AS subject_code, " +
                "sub.name AS subject_name, " +
                "u.full_name AS teacher_name, " +
                "cs.teacher_id, " +
                "cs.subject_id " +
                "FROM classes c " +
                "JOIN class_subjects cs ON cs.class_id = c.class_id AND cs.teacher_id = ? " +
                "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                "WHERE c.class_id = ? LIMIT 1";

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, teacherId);
            pstmt.setInt(2, teacherId);
            pstmt.setInt(3, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ClassEntity entity = mapResultSet(rs);
                    entity.setSubjectList(findClassSubjects(classId));
                    return entity;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tạo lớp mới (dành cho Expert/Admin) và gán môn + giảng viên nếu có.
     * 
     * @author QuynhDNHE194681
     */
    public boolean createClass(ClassEntity cls) {
        int id = createClassAndReturnId(cls);
        return id > 0;
    }

    /**
     * Tạo lớp mới và trả về class_id vừa được tạo.
     * 
     * @author QuynhDNHE194681
     */
    public int createClassAndReturnId(ClassEntity cls) {
        String sql = "INSERT INTO classes (semester_id, class_code, class_name, description, status, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        try (Connection conn = getDbConn();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (cls.getSemesterId() != null && cls.getSemesterId() > 0) {
                pstmt.setInt(1, cls.getSemesterId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }
            pstmt.setString(2, cls.getClassCode().trim());
            pstmt.setString(3, cls.getClassName().trim());
            pstmt.setString(4, cls.getDescription());
            pstmt.setString(5, cls.getStatus() != null ? cls.getStatus() : "ACTIVE");

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int classId = keys.getInt(1);
                        cls.setClassId(classId);

                        // Gán môn và giảng viên vào class_subjects nếu được cung cấp
                        if (cls.getSubjectId() != null && cls.getSubjectId() > 0 && cls.getTeacherId() > 0) {
                            assignSubjectAndTeacher(classId, cls.getSubjectId(), cls.getTeacherId());
                        }
                        return classId;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Gán môn học và giảng viên vào lớp (class_subjects).
     * 
     * @author QuynhDNHE194681
     */
    public boolean assignSubjectAndTeacher(int classId, int subjectId, int teacherId) {
        String sql = "INSERT INTO class_subjects (class_id, subject_id, teacher_id, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP) " +
                "ON CONFLICT (class_id, subject_id) DO UPDATE SET teacher_id = EXCLUDED.teacher_id, status = 'ACTIVE', updated_at = CURRENT_TIMESTAMP";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, subjectId);
            ps.setInt(3, teacherId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Xóa phân công môn & giảng viên khỏi lớp.
     * 
     * @author QuynhDNHE194681
     */
    public boolean removeSubjectAndTeacher(int classId, int subjectId, int teacherId) {
        String sql = "DELETE FROM class_subjects WHERE class_id = ? AND subject_id = ? AND teacher_id = ?";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, subjectId);
            ps.setInt(3, teacherId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Cập nhật thông tin cơ bản của lớp và phân công môn/giảng viên.
     * 
     * @author QuynhDNHE194681
     */
    public boolean updateClass(ClassEntity cls) {
        String sql = "UPDATE classes SET semester_id = ?, class_name = ?, description = ?, status = ?, updated_at = CURRENT_TIMESTAMP "
                +
                "WHERE class_id = ?";
        try (Connection conn = getDbConn();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (cls.getSemesterId() != null && cls.getSemesterId() > 0) {
                pstmt.setInt(1, cls.getSemesterId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }
            pstmt.setString(2, cls.getClassName().trim());
            pstmt.setString(3, cls.getDescription());
            pstmt.setString(4, cls.getStatus());
            pstmt.setInt(5, cls.getClassId());

            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                // Cập nhật hoặc bổ sung phân công giảng viên và môn học nếu có
                if (cls.getSubjectId() != null && cls.getSubjectId() > 0 && cls.getTeacherId() > 0) {
                    assignSubjectAndTeacher(cls.getClassId(), cls.getSubjectId(), cls.getTeacherId());
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa lớp theo classId. Không cho xóa nếu lớp đã có sinh viên đăng ký.
     * 
     * @author QuynhDNHE194681
     */
    public boolean deleteClass(int classId) {
        String countSql = "SELECT COUNT(*) FROM class_students WHERE class_id = ?";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(countSql)) {
            pstmt.setInt(1, classId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        String sql = "DELETE FROM classes WHERE class_id = ?";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, classId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa lớp theo classId và teacherId.
     * 
     * @author QuynhDNHE194681
     */
    public boolean deleteClass(int classId, int teacherId) {
        return deleteClass(classId);
    }

    /**
     * Kiểm tra xem mã lớp đã tồn tại hay chưa.
     * 
     * @author QuynhDNHE194681
     */
    public boolean existsClassCode(String classCode) {
        String sql = "SELECT 1 FROM classes WHERE LOWER(class_code) = LOWER(?)";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, classCode.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Kiểm tra xem mã lớp đã tồn tại hay chưa, loại trừ classId hiện tại.
     * 
     * @author QuynhDNHE194681
     */
    public boolean existsClassCode(String classCode, int excludeClassId) {
        String sql = "SELECT 1 FROM classes WHERE LOWER(class_code) = LOWER(?) AND class_id <> ?";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, classCode.trim());
            pstmt.setInt(2, excludeClassId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Tìm lớp học theo mã lớp (classCode).
     * 
     * @author QuynhDNHE194681
     */
    public ClassEntity findByClassCode(String classCode) {
        String sql = "SELECT c.class_id, c.semester_id, c.class_code, c.class_name, c.description, c.status, c.created_at, c.updated_at, "
                +
                "(SELECT COUNT(*) FROM class_students cs WHERE cs.class_id = c.class_id) AS student_count, " +
                "(SELECT COUNT(*) FROM groups g WHERE g.class_id = c.class_id) AS group_count, " +
                "(SELECT COUNT(*) FROM assignments a WHERE a.class_id = c.class_id) AS assignment_count, " +
                "sem.name AS semester_name, " +
                "sub.code AS subject_code, " +
                "sub.name AS subject_name, " +
                "u.full_name AS teacher_name, " +
                "cs.teacher_id, " +
                "cs.subject_id " +
                "FROM classes c " +
                "LEFT JOIN class_subjects cs ON cs.class_id = c.class_id " +
                "LEFT JOIN settings sem ON sem.setting_id = c.semester_id AND sem.type = 'SEMESTER' " +
                "LEFT JOIN settings sub ON sub.setting_id = cs.subject_id AND sub.type = 'SUBJECT' " +
                "LEFT JOIN users u ON u.user_id = cs.teacher_id " +
                "WHERE LOWER(c.class_code) = LOWER(?) LIMIT 1";

        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, classCode.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Đếm tổng số lớp mà giảng viên phụ trách.
     * 
     * @author QuynhDNHE194681
     */
    public int countByTeacher(int teacherId) {
        String sql = "SELECT COUNT(DISTINCT class_id) FROM class_subjects WHERE teacher_id = ?";
        try (Connection conn = getDbConn(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, teacherId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lấy danh sách toàn bộ môn học từ bảng settings (type = 'SUBJECT').
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Subject> findAllSubjects() {
        return findSubjectsByStatus(false);
    }

    /**
     * Lấy danh sách môn học ACTIVE để phân công khi tạo lớp. Nếu không có môn active thì fallback lấy toàn bộ.
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Subject> findActiveSubjects() {
        List<com.example.ams.entity.Subject> active = findSubjectsByStatus(true);
        if (active == null || active.isEmpty()) {
            return findAllSubjects();
        }
        return active;
    }

    /**
     * Lấy danh sách môn học theo trạng thái hoạt động.
     * 
     * @author QuynhDNHE194681
     */
    private List<com.example.ams.entity.Subject> findSubjectsByStatus(boolean activeOnly) {
        List<com.example.ams.entity.Subject> list = new ArrayList<>();
        String sql = "SELECT setting_id, code, name, description, status FROM settings " +
                "WHERE type = 'SUBJECT' " +
                (activeOnly ? "AND (UPPER(status) = 'ACTIVE' OR status IS NULL) " : "") +
                "ORDER BY code ASC";
        try (Connection conn = getDbConn();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                com.example.ams.entity.Subject s = new com.example.ams.entity.Subject();
                s.setId(rs.getInt("setting_id"));
                s.setSubjectCode(rs.getString("code"));
                s.setSubjectName(rs.getString("name"));
                s.setDescription(rs.getString("description"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách toàn bộ học kỳ từ bảng settings (type = 'SEMESTER').
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Semester> findAllSemesters() {
        return findSemestersByStatus(false);
    }

    /**
     * Lấy danh sách học kỳ ACTIVE hoặc UPCOMING để tạo lớp mới. Nếu không có học kỳ active thì fallback lấy toàn bộ.
     * 
     * @author QuynhDNHE194681
     */
    public List<com.example.ams.entity.Semester> findActiveSemesters() {
        List<com.example.ams.entity.Semester> active = findSemestersByStatus(true);
        if (active == null || active.isEmpty()) {
            return findAllSemesters();
        }
        return active;
    }

    /**
     * Lấy danh sách học kỳ theo trạng thái hoạt động.
     * 
     * @author QuynhDNHE194681
     */
    private List<com.example.ams.entity.Semester> findSemestersByStatus(boolean activeOnly) {
        List<com.example.ams.entity.Semester> list = new ArrayList<>();
        String sql = "SELECT setting_id, name, code, status FROM settings " +
                "WHERE type = 'SEMESTER' " +
                (activeOnly ? "AND (UPPER(status) IN ('ACTIVE', 'UPCOMING') OR status IS NULL) " : "") +
                "ORDER BY start_date DESC NULLS LAST, setting_id DESC";
        try (Connection conn = getDbConn();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                com.example.ams.entity.Semester s = new com.example.ams.entity.Semester();
                s.setSemesterId(rs.getInt("setting_id"));
                s.setName(rs.getString("name"));
                s.setStatus(rs.getString("status"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Ánh xạ ResultSet thành đối tượng ClassEntity.
     * 
     * @author QuynhDNHE194681
     */
    private ClassEntity mapResultSet(ResultSet rs) throws SQLException {
        ClassEntity cls = new ClassEntity();
        cls.setClassId(rs.getInt("class_id"));
        cls.setClassCode(rs.getString("class_code"));
        cls.setClassName(rs.getString("class_name"));
        cls.setDescription(rs.getString("description"));
        cls.setStatus(rs.getString("status"));
        cls.setCreatedAt(rs.getTimestamp("created_at"));
        cls.setUpdatedAt(rs.getTimestamp("updated_at"));

        try {
            int tid = rs.getInt("teacher_id");
            if (!rs.wasNull())
                cls.setTeacherId(tid);
        } catch (SQLException ignored) {
        }
        try {
            int semId = rs.getInt("semester_id");
            if (!rs.wasNull())
                cls.setSemesterId(semId);
        } catch (SQLException ignored) {
        }
        try {
            int sid = rs.getInt("subject_id");
            if (!rs.wasNull())
                cls.setSubjectId(sid);
        } catch (SQLException ignored) {
        }
        try {
            cls.setStudentCount(rs.getInt("student_count"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setGroupCount(rs.getInt("group_count"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setAssignmentCount(rs.getInt("assignment_count"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setTeacherName(rs.getString("teacher_name"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setSemesterName(rs.getString("semester_name"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setSubjectCode(rs.getString("subject_code"));
        } catch (SQLException ignored) {
        }
        try {
            cls.setSubjectName(rs.getString("subject_name"));
        } catch (SQLException ignored) {
        }

        return cls;
    }
}
