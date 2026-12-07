package com.example.ams.dao;

import com.example.ams.dto.TimeLogDTO;
import com.example.ams.entity.TimeLog;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn và lưu timelog, giới hạn theo quyền sở hữu của sinh viên. */
public class TimeLogDAO extends BaseDAO {
    private static final String SELECT_COLUMNS = "SELECT tl.time_log_id, tl.task_id, tl.student_id, tl.start_time, tl.end_time, " +
            "tl.total_hours, tl.description, t.display_order, t.task_name, a.title AS assignment_title, " +
            "c.class_name, NULL::text AS group_name, u.full_name AS student_name " +
            "FROM time_logs tl JOIN tasks t ON t.task_id = tl.task_id " +
            "JOIN assignments a ON a.assignment_id = t.assignment_id " +
            "JOIN classes c ON c.class_id = a.class_id " +
            "JOIN users u ON u.user_id = tl.student_id ";

    // Tìm timelog của sinh viên theo task, từ khóa và khoảng ngày.
    public List<TimeLogDTO> findForStudent(int studentId, Integer taskId, String keyword, LocalDate from, LocalDate until) throws SQLException {
        return find(false, studentId, taskId, keyword, from, until);
    }

    // Tìm timelog trong các lớp thuộc giảng viên (truy vấn hỗ trợ, không mở giao diện timelog cho role này).
    public List<TimeLogDTO> findForTeacher(int teacherId, Integer taskId, String keyword, LocalDate from, LocalDate until) throws SQLException {
        return find(true, teacherId, taskId, keyword, from, until);
    }

    // Tạo truy vấn danh sách có điều kiện quyền truy cập, bộ lọc và ánh xạ kết quả sang DTO.
    private List<TimeLogDTO> find(boolean teacher, int actorId, Integer taskId, String keyword, LocalDate from, LocalDate until) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        sql.append(teacher ? "WHERE EXISTS (SELECT 1 FROM class_subjects cs WHERE cs.class_id = a.class_id AND cs.teacher_id = ?) " : "WHERE tl.student_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(actorId);
        if (taskId != null) { sql.append("AND tl.task_id = ? "); args.add(taskId); }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (LOWER(t.task_name) LIKE ? OR LOWER(COALESCE(tl.description, '')) LIKE ?) ");
            String term = "%" + keyword.trim().toLowerCase() + "%";
            args.add(term); args.add(term);
        }
        if (from != null) { sql.append("AND tl.start_time >= ? "); args.add(Timestamp.valueOf(from.atStartOfDay())); }
        if (until != null) { sql.append("AND tl.start_time < ? "); args.add(Timestamp.valueOf(until.atStartOfDay())); }
        sql.append("ORDER BY tl.start_time DESC, tl.time_log_id DESC");

        List<TimeLogDTO> logs = new ArrayList<>();
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) logs.add(map(rs)); }
        }
        return logs;
    }

    // Tìm một timelog theo ID và xác nhận bản ghi thuộc đúng sinh viên.
    public TimeLogDTO findStudentLog(int logId, int studentId) throws SQLException {
        return findOne(logId, "tl.student_id = ?", studentId);
    }

    // Tìm một timelog theo ID trong phạm vi lớp do giảng viên quản lý.
    public TimeLogDTO findTeacherLog(int logId, int teacherId) throws SQLException {
        return findOne(logId, "c.teacher_id = ?", teacherId);
    }

    // Chạy truy vấn lấy chi tiết timelog kèm điều kiện quyền truy cập tương ứng.
    private TimeLogDTO findOne(int logId, String permissionPredicate, int actorId) throws SQLException {
        String sql = SELECT_COLUMNS + "WHERE tl.time_log_id = ? AND " + permissionPredicate;
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, logId); ps.setInt(2, actorId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    /**
     * MinhPT original saveStudentLog
     * public void saveStudentLog(TimeLog log, Integer logId, int dailyLimit) {
     *     khoa user va tu them quy tac gioi han 16 gio moi ngay
     * }
     */
    /** HuyLQ update: Luu time log dung UC23 va khong them quy tac gioi han ngoai yeu cau */
    public void saveStudentLog(TimeLog log, Integer logId) throws SQLException {
        try (Connection conn = getDbConn()) {
            if (logId == null) {
                String sql = "INSERT INTO time_logs " +
                        "(task_id, student_id, start_time, end_time, total_hours, description, created_at, updated_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    bind(ps, log, 1);
                    ps.executeUpdate();
                }
                return;
            }

            String sql = "UPDATE time_logs SET task_id = ?, start_time = ?, end_time = ?, total_hours = ?, " +
                    "description = ?, updated_at = CURRENT_TIMESTAMP WHERE time_log_id = ? AND student_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, log.getTaskId());
                ps.setTimestamp(2, Timestamp.valueOf(log.getStartTime()));
                ps.setTimestamp(3, Timestamp.valueOf(log.getEndTime()));
                ps.setBigDecimal(4, log.getTotalHours());
                ps.setString(5, log.getDescription());
                ps.setInt(6, logId);
                ps.setInt(7, log.getStudentId());
                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Time log was not found or is not available to your account.");
                }
            }
        }
    }

    // Gán các trường entity timelog vào PreparedStatement khi thêm bản ghi mới.
    private void bind(PreparedStatement ps, TimeLog log, int start) throws SQLException {
        ps.setInt(start, log.getTaskId()); ps.setInt(start + 1, log.getStudentId());
        ps.setTimestamp(start + 2, Timestamp.valueOf(log.getStartTime())); ps.setTimestamp(start + 3, Timestamp.valueOf(log.getEndTime()));
        ps.setBigDecimal(start + 4, log.getTotalHours()); ps.setString(start + 5, log.getDescription());
    }

    // Xóa timelog chỉ khi ID bản ghi và ID sinh viên cùng khớp.
    public boolean deleteStudentLog(int logId, int studentId) throws SQLException {
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement("DELETE FROM time_logs WHERE time_log_id = ? AND student_id = ?")) {
            ps.setInt(1, logId); ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    // Ánh xạ một dòng kết quả SQL cùng thông tin task/lớp sang DTO cho controller và JSP.
    private TimeLogDTO map(ResultSet rs) throws SQLException {
        TimeLogDTO dto = new TimeLogDTO();
        dto.setTimeLogId(rs.getInt("time_log_id")); dto.setTaskId(rs.getInt("task_id")); dto.setStudentId(rs.getInt("student_id"));
        dto.setDisplayOrder(rs.getInt("display_order")); dto.setStudentName(rs.getString("student_name"));
        dto.setTaskName(rs.getString("task_name")); dto.setAssignmentTitle(rs.getString("assignment_title"));
        dto.setClassName(rs.getString("class_name")); dto.setGroupName(rs.getString("group_name"));
        Timestamp start = rs.getTimestamp("start_time"), end = rs.getTimestamp("end_time");
        if (start != null) dto.setStartTime(start.toLocalDateTime()); if (end != null) dto.setEndTime(end.toLocalDateTime());
        dto.setTotalHours(rs.getBigDecimal("total_hours")); dto.setDescription(rs.getString("description"));
        return dto;
    }
}
