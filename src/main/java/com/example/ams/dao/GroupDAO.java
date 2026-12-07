package com.example.ams.dao;

import com.example.ams.entity.Group;
import com.example.ams.entity.GroupStudent;
import com.example.ams.dto.ClassStudentDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Data Access Object quản lý dữ liệu nhóm học tập và phân chia nhóm (groups, group_students).
 *
 * @author QuynhDNHE194681
 */
public class GroupDAO extends BaseDAO {

    private static volatile boolean globalStatusSynced = false;

    /**
     * Đồng bộ trạng thái toàn cục cho tất cả dữ liệu nhóm có sẵn trong database một lần khi khởi động.
     * Đồng thời đảm bảo gỡ bỏ ràng buộc duy nhất cấp lớp (uq_groups_class_name) để các Assignment khác nhau có thể trùng tên nhóm.
     */
    public void ensureGlobalStatusSync() {
        if (!globalStatusSynced) {
            synchronized (GroupDAO.class) {
                if (!globalStatusSynced) {
                    try (Connection c = getDbConn();
                         Statement st = c.createStatement()) {
                        // Drop class-wide unique constraint so group names can be reused across different assignments
                        st.execute("ALTER TABLE groups DROP CONSTRAINT IF EXISTS uq_groups_class_name");
                    } catch (Exception e) {
                        System.err.println("[GroupDAO.ensureGlobalStatusSync] Could not drop uq_groups_class_name: " + e.getMessage());
                    }
                    syncGroupStatusesWithAssignments(null, null);
                    globalStatusSynced = true;
                }
            }
        }
    }

    /**
     * Lấy kết nối cơ sở dữ liệu từ BaseDAO để phục vụ Transaction.
     *
     * @author QuynhDNHE194681
     */
    public Connection getConnection() throws SQLException {
        ensureGlobalStatusSync();
        return getDbConn();
    }

    /**
     * Tự động đồng bộ trạng thái nhóm dựa theo tiến độ / hạn của bài Assignment được giao:
     * - Bài Assignment đã hết hạn (due_date < CURRENT_TIMESTAMP) hoặc đã CLOSED/COMPLETED,
     *   hoặc học kỳ đã xong, hoặc bài nộp đã được chấm điểm -> Status = 'COMPLETED'
     * - Bài Assignment chưa bắt đầu (start_date > CURRENT_TIMESTAMP) hoặc PLANNED/UPCOMING -> Status = 'PLANNED'
     * - Bài Assignment đang trong thời gian thực hiện -> Status = 'ACTIVE'
     *
     * Áp dụng cho cả dữ liệu có sẵn trong database.
     *
     * @author QuynhDNHE194681
     */
    public void syncCompletedGroupStatus(Integer classId, Integer groupId) {
        syncGroupStatusesWithAssignments(classId, groupId);
    }

    public void syncGroupStatusesWithAssignments(Integer classId, Integer groupId) {
        StringBuilder whereClause = new StringBuilder("WHERE 1=1 ");
        List<Integer> params = new ArrayList<>();
        if (classId != null && classId > 0) {
            whereClause.append("AND g.class_id = ? ");
            params.add(classId);
        }
        if (groupId != null && groupId > 0) {
            whereClause.append("AND g.group_id = ? ");
            params.add(groupId);
        }

        String sql = "UPDATE groups g SET status = CASE " +
                "  WHEN EXISTS ( " +
                "    SELECT 1 FROM assignment_scopes asco " +
                "    JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "    WHERE asco.group_id = g.group_id AND (asco.scope_type IS NULL OR UPPER(asco.scope_type) = 'GROUP') AND ( " +
                "      UPPER(a.status) IN ('COMPLETED', 'CLOSED') " +
                "      OR (a.due_date IS NOT NULL AND a.due_date < CURRENT_TIMESTAMP) " +
                "    ) " +
                "  ) OR EXISTS ( " +
                "    SELECT 1 FROM classes cl " +
                "    LEFT JOIN settings sem ON sem.setting_id = cl.semester_id " +
                "    WHERE cl.class_id = g.class_id AND ( " +
                "      cl.status = 'COMPLETED' " +
                "      OR UPPER(sem.status) IN ('COMPLETED', 'CLOSED', 'ARCHIVED') " +
                "      OR (sem.end_date IS NOT NULL AND sem.end_date < CURRENT_DATE) " +
                "    ) " +
                "  ) OR EXISTS ( " +
                "    SELECT 1 FROM submissions sub " +
                "    LEFT JOIN assignments asg ON asg.assignment_id = sub.assignment_id " +
                "    WHERE sub.group_id = g.group_id AND ( " +
                "      UPPER(sub.status) IN ('GRADED', 'EVALUATED') " +
                "      OR sub.result IS NOT NULL " +
                "      OR (asg.due_date IS NOT NULL AND asg.due_date < CURRENT_TIMESTAMP) " +
                "      OR UPPER(asg.status) IN ('COMPLETED', 'CLOSED') " +
                "    ) " +
                "  ) OR EXISTS ( " +
                "    SELECT 1 FROM assignments a " +
                "    WHERE a.class_id = g.class_id AND g.description LIKE '%assignment #' || a.assignment_id AND ( " +
                "      UPPER(a.status) IN ('COMPLETED', 'CLOSED') " +
                "      OR (a.due_date IS NOT NULL AND a.due_date < CURRENT_TIMESTAMP) " +
                "    ) " +
                "  ) THEN 'COMPLETED' " +
                "  WHEN EXISTS ( " +
                "    SELECT 1 FROM assignment_scopes asco " +
                "    JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "    WHERE asco.group_id = g.group_id AND (asco.scope_type IS NULL OR UPPER(asco.scope_type) = 'GROUP') AND ( " +
                "      (a.start_date IS NOT NULL AND a.start_date > CURRENT_TIMESTAMP) " +
                "      OR UPPER(a.status) IN ('PLANNED', 'UPCOMING') " +
                "    ) " +
                "  ) OR EXISTS ( " +
                "    SELECT 1 FROM assignments a " +
                "    WHERE a.class_id = g.class_id AND g.description LIKE '%assignment #' || a.assignment_id AND ( " +
                "      (a.start_date IS NOT NULL AND a.start_date > CURRENT_TIMESTAMP) " +
                "      OR UPPER(a.status) IN ('PLANNED', 'UPCOMING') " +
                "    ) " +
                "  ) THEN 'PLANNED' " +
                "  WHEN EXISTS ( " +
                "    SELECT 1 FROM assignment_scopes asco " +
                "    WHERE asco.group_id = g.group_id AND (asco.scope_type IS NULL OR UPPER(asco.scope_type) = 'GROUP') " +
                "  ) OR EXISTS ( " +
                "    SELECT 1 FROM assignments a " +
                "    WHERE a.class_id = g.class_id AND g.description LIKE '%assignment #' || a.assignment_id " +
                "  ) THEN 'ACTIVE' " +
                "  ELSE g.status " +
                "END, updated_at = CURRENT_TIMESTAMP " +
                whereClause.toString();

        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                p.setInt(i + 1, params.get(i));
            }
            p.executeUpdate();
        } catch (Exception e) {
            System.err.println("[GroupDAO.syncGroupStatusesWithAssignments] Error: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra xem nhóm đã bắt đầu hoặc hoàn thành làm việc hay chưa.
     * Nhóm được coi là đã bắt đầu / hoàn thành (không thể thay đổi) nếu:
     * - Bài tập (Assignment) được giao cho nhóm đã bắt đầu (start_date <= NOW) hoặc đã hoàn thành/hết hạn.
     * - Lớp hoặc Học kỳ đã hoàn thành.
     * - Đã có bài nộp (submissions).
     * - Hoặc có task thuộc scope của nhóm đang thực hiện (IN_PROGRESS, COMPLETED, DONE).
     * - Hoặc có time_log được ghi nhận.
     *
     * @author QuynhDNHE194681
     */
    public boolean hasGroupStartedWork(int groupId) {
        String q = "SELECT (" +
                "  EXISTS (SELECT 1 FROM submissions WHERE group_id = ?) " +
                "  OR EXISTS (" +
                "    SELECT 1 FROM tasks t " +
                "    JOIN assignment_scopes s ON s.assignment_id = t.assignment_id AND s.scope_type='GROUP' " +
                "    JOIN group_students member ON member.group_id=s.group_id AND member.user_id=t.assignee_id AND UPPER(member.status)='ACTIVE' " +
                "    WHERE s.group_id = ? AND UPPER(t.status) IN ('IN_PROGRESS', 'COMPLETED', 'DONE') " +
                "  ) " +
                "  OR EXISTS (" +
                "    SELECT 1 FROM time_logs tl " +
                "    JOIN tasks t ON t.task_id = tl.task_id " +
                "    JOIN assignment_scopes s ON s.assignment_id = t.assignment_id AND s.scope_type='GROUP' " +
                "    JOIN group_students member ON member.group_id=s.group_id AND member.user_id=t.assignee_id AND UPPER(member.status)='ACTIVE' " +
                "    WHERE s.group_id = ? " +
                "  )" +
                "  OR EXISTS (" +
                "    SELECT 1 FROM assignment_scopes asco " +
                "    JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "    WHERE asco.group_id = ? AND (" +
                "      UPPER(a.status) IN ('COMPLETED', 'CLOSED') " +
                "      OR (a.due_date IS NOT NULL AND a.due_date < CURRENT_TIMESTAMP) " +
                "      OR (" +
                "        UPPER(a.status) IN ('ACTIVE', 'PUBLISHED', 'IN_PROGRESS') " +
                "        AND (a.start_date IS NULL OR a.start_date <= CURRENT_TIMESTAMP)" +
                "      )" +
                "    )" +
                "  )" +
                "  OR EXISTS (" +
                "    SELECT 1 FROM classes cl " +
                "    JOIN groups gr ON gr.class_id = cl.class_id " +
                "    LEFT JOIN settings sem ON sem.setting_id = cl.semester_id " +
                "    WHERE gr.group_id = ? AND (" +
                "      UPPER(cl.status) = 'COMPLETED' " +
                "      OR UPPER(sem.status) IN ('COMPLETED', 'CLOSED', 'ARCHIVED') " +
                "      OR (sem.end_date IS NOT NULL AND sem.end_date < CURRENT_DATE)" +
                "    )" +
                "  )" +
                ") AS started";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, groupId);
            p.setInt(2, groupId);
            p.setInt(3, groupId);
            p.setInt(4, groupId);
            p.setInt(5, groupId);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return r.getBoolean("started");
                }
            }
        } catch (Exception e) {
            System.err.println("[GroupDAO.hasGroupStartedWork] Error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Lấy tập hợp các ID nhóm trong lớp đã bắt đầu làm việc.
     *
     * @author QuynhDNHE194681
     */
    public java.util.Set<Integer> findGroupIdsWithStartedWork(int classId) {
        java.util.Set<Integer> set = new java.util.HashSet<>();
        String q = "SELECT DISTINCT g.group_id " +
                "FROM groups g " +
                "WHERE g.class_id = ? AND (" +
                "  EXISTS (SELECT 1 FROM submissions sub WHERE sub.group_id = g.group_id) " +
                "  OR EXISTS (" +
                "    SELECT 1 FROM tasks t " +
                "    JOIN assignment_scopes s ON s.assignment_id = t.assignment_id AND s.scope_type='GROUP' " +
                "    JOIN group_students member ON member.group_id=s.group_id AND member.user_id=t.assignee_id AND UPPER(member.status)='ACTIVE' " +
                "    WHERE s.group_id = g.group_id AND UPPER(t.status) IN ('IN_PROGRESS', 'COMPLETED', 'DONE') " +
                "  ) " +
                "  OR EXISTS (" +
                "    SELECT 1 FROM time_logs tl " +
                "    JOIN tasks t ON t.task_id = tl.task_id " +
                "    JOIN assignment_scopes s ON s.assignment_id = t.assignment_id AND s.scope_type='GROUP' " +
                "    JOIN group_students member ON member.group_id=s.group_id AND member.user_id=t.assignee_id AND UPPER(member.status)='ACTIVE' " +
                "    WHERE s.group_id = g.group_id " +
                "  )" +
                "  OR EXISTS (" +
                "    SELECT 1 FROM assignment_scopes asco " +
                "    JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "    WHERE asco.group_id = g.group_id AND (" +
                "      UPPER(a.status) IN ('COMPLETED', 'CLOSED') " +
                "      OR (a.due_date IS NOT NULL AND a.due_date < CURRENT_TIMESTAMP) " +
                "      OR (" +
                "        UPPER(a.status) IN ('ACTIVE', 'PUBLISHED', 'IN_PROGRESS') " +
                "        AND (a.start_date IS NULL OR a.start_date <= CURRENT_TIMESTAMP)" +
                "      )" +
                "    )" +
                "  )" +
                "  OR EXISTS (" +
                "    SELECT 1 FROM classes cl " +
                "    LEFT JOIN settings sem ON sem.setting_id = cl.semester_id " +
                "    WHERE cl.class_id = g.class_id AND (" +
                "      UPPER(cl.status) = 'COMPLETED' " +
                "      OR UPPER(sem.status) IN ('COMPLETED', 'CLOSED', 'ARCHIVED') " +
                "      OR (sem.end_date IS NOT NULL AND sem.end_date < CURRENT_DATE)" +
                "    )" +
                "  )" +
                ")";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    set.add(r.getInt("group_id"));
                }
            }
        } catch (Exception e) {
            System.err.println("[GroupDAO.findGroupIdsWithStartedWork] Error: " + e.getMessage());
        }
        return set;
    }

    /**
     * Lấy danh sách các nhóm trong một lớp kèm số lượng thành viên mỗi nhóm.
     *
     * @author QuynhDNHE194681
     */
    public List<Group> findByClass(int classId) throws SQLException {
        ensureGlobalStatusSync();
        syncGroupStatusesWithAssignments(classId, null);
        String q = "SELECT g.group_id, g.class_id, g.group_name, g.description, g.status, " +
                "COUNT(gs.user_id) AS member_count " +
                "FROM groups g " +
                "LEFT JOIN group_students gs ON gs.group_id = g.group_id " +
                "WHERE g.class_id = ? " +
                "GROUP BY g.group_id, g.class_id, g.group_name, g.description, g.status " +
                "ORDER BY g.group_name";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                List<Group> list = new ArrayList<>();
                while (r.next()) {
                    list.add(map(r));
                }
                return list;
            }
        }
    }

    /**
     * Tìm thông tin nhóm theo groupId kèm số lượng thành viên.
     *
     * @author QuynhDNHE194681
     */
    public Group findById(int groupId) throws SQLException {
        ensureGlobalStatusSync();
        syncGroupStatusesWithAssignments(null, groupId);
        String q = "SELECT g.group_id, g.class_id, g.group_name, g.description, g.status, " +
                "COUNT(gs.user_id) AS member_count " +
                "FROM groups g " +
                "LEFT JOIN group_students gs ON gs.group_id = g.group_id " +
                "WHERE g.group_id = ? " +
                "GROUP BY g.group_id, g.class_id, g.group_name, g.description, g.status";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, groupId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    /**
     * Tìm nhóm theo tên nhóm và classId.
     *
     * @author QuynhDNHE194681
     */
    /** Duplicate names are rejected within one Assignment, not across a whole Class. */
    public boolean existsGroupNameInAssignment(int classId, int assignmentId,
                                               String groupName, Integer excludeGroupId) throws SQLException {
        String sql = "SELECT 1 FROM groups g JOIN assignment_scopes sc ON sc.group_id = g.group_id "
                + "WHERE g.class_id = ? AND sc.assignment_id = ? AND (sc.scope_type IS NULL OR UPPER(sc.scope_type) = 'GROUP') "
                + "AND (LOWER(TRIM(g.group_name)) = LOWER(TRIM(?)) OR REPLACE(LOWER(TRIM(g.group_name)), ' ', '') = REPLACE(LOWER(TRIM(?)), ' ', '')) "
                + "AND (? IS NULL OR g.group_id <> ?) LIMIT 1";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, assignmentId);
            String name = groupName != null ? groupName.trim() : "";
            p.setString(3, name);
            p.setString(4, name);
            if (excludeGroupId == null) {
                p.setNull(5, Types.INTEGER);
                p.setNull(6, Types.INTEGER);
            } else {
                p.setInt(5, excludeGroupId);
                p.setInt(6, excludeGroupId);
            }
            try (ResultSet r = p.executeQuery()) { return r.next(); }
        }
    }

    public Group findByNameAndClass(String name, int classId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(
                     "SELECT * FROM groups WHERE class_id = ? AND LOWER(group_name) = LOWER(?)")) {
            p.setInt(1, classId);
            p.setString(2, name != null ? name.trim() : "");
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    /**
     * Thêm mới nhóm và trả về groupId được tạo (sử dụng connection truyền vào).
     */
    public int save(Group x, Connection c) throws SQLException {
        String q = "INSERT INTO groups(class_id, group_name, description, status, created_at, updated_at) " +
                "VALUES(?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        try (PreparedStatement p = c.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, x.getClassId());
            p.setString(2, x.getGroupName() != null ? x.getGroupName().trim() : "");
            p.setString(3, x.getDescription());
            p.setString(4, x.getStatus() != null ? x.getStatus() : "ACTIVE");

            int affected = p.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = p.getGeneratedKeys()) {
                    if (keys.next()) {
                        int gid = keys.getInt(1);
                        x.setGroupId(gid);
                        return gid;
                    }
                }
            }
            return 0;
        }
    }

    /**
     * Thêm mới nhóm và trả về groupId được tạo.
     *
     * @author QuynhDNHE194681
     */
    public int save(Group x) throws SQLException {
        try (Connection c = getDbConn()) {
            return save(x, c);
        }
    }

    /**
     * Cập nhật thông tin nhóm (sử dụng connection riêng).
     *
     * @author QuynhDNHE194681
     */
    public void update(Group x) throws SQLException {
        try (Connection c = getDbConn()) {
            update(x, c);
        }
    }

    /**
     * Cập nhật thông tin nhóm trong Transaction.
     *
     * @author QuynhDNHE194681
     */
    public void update(Group x, Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "UPDATE groups SET group_name = ?, description = ?, status = ?, updated_at = CURRENT_TIMESTAMP " +
                        "WHERE group_id = ?")) {
            p.setString(1, x.getGroupName() != null ? x.getGroupName().trim() : "");
            p.setString(2, x.getDescription());
            p.setString(3, x.getStatus() != null ? x.getStatus() : "ACTIVE");
            p.setInt(4, x.getGroupId());
            p.executeUpdate();
        }
    }

    /**
     * Xóa nhóm cùng dữ liệu thành viên và phân công bài tập liên quan.
     *
     * @author QuynhDNHE194681
     */
    public void delete(int groupId) throws SQLException {
        try (Connection c = getDbConn()) {
            try (PreparedStatement p = c.prepareStatement("DELETE FROM group_students WHERE group_id = ?")) {
                p.setInt(1, groupId);
                p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM assignment_scopes WHERE group_id = ?")) {
                p.setInt(1, groupId);
                p.executeUpdate();
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM groups WHERE group_id = ?")) {
                p.setInt(1, groupId);
                p.executeUpdate();
            }
        }
    }

    /**
     * Gán sinh viên vào nhóm thông qua đối tượng GroupStudent.
     *
     * @author QuynhDNHE194681
     */
    public int saveGroupStudent(GroupStudent x) throws SQLException {
        int studentId = x.getClassStudentId() != null ? x.getClassStudentId() : 0;
        if (studentId <= 0) return 0;
        try (Connection c = getDbConn()) {
            return saveGroupStudent(x.getGroupId(), studentId, x.getStatus() != null ? x.getStatus() : "ACTIVE", c);
        }
    }

    /**
     * Gán sinh viên vào nhóm trong Transaction.
     *
     * @author QuynhDNHE194681
     */
    public int saveGroupStudent(int groupId, int studentId, String status, Connection c) throws SQLException {
        if (studentId <= 0 || groupId <= 0) return 0;
        String q = "INSERT INTO group_students(group_id, user_id, status, created_at, updated_at) " +
                "VALUES(?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP) " +
                "ON CONFLICT (group_id, user_id) DO UPDATE SET status = EXCLUDED.status, updated_at = CURRENT_TIMESTAMP";
        try (PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, groupId);
            p.setInt(2, studentId);
            p.setString(3, status != null ? status : "ACTIVE");
            return p.executeUpdate();
        }
    }

    /**
     * Xóa toàn bộ thành viên của nhóm.
     *
     * @author QuynhDNHE194681
     */
    public void clearMembers(int groupId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement("DELETE FROM group_students WHERE group_id = ?")) {
            p.setInt(1, groupId);
            p.executeUpdate();
        }
    }

    /**
     * Xóa một sinh viên khỏi nhóm.
     *
     * @author QuynhDNHE194681
     */
    public void removeGroupStudent(int groupId, int studentId) throws SQLException {
        try (Connection c = getDbConn()) {
            removeGroupStudent(groupId, studentId, c);
        }
    }

    /**
     * Xóa một sinh viên khỏi nhóm trong Transaction.
     *
     * @author QuynhDNHE194681
     */
    public void removeGroupStudent(int groupId, int studentId, Connection c) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "DELETE FROM group_students WHERE group_id = ? AND user_id = ?")) {
            p.setInt(1, groupId);
            p.setInt(2, studentId);
            p.executeUpdate();
        }
    }

    /**
     * Lấy danh sách ID người dùng (user_id) là thành viên của nhóm.
     *
     * @author QuynhDNHE194681
     */
    public List<Integer> findMemberUserIds(int groupId) throws SQLException {
        try (Connection c = getDbConn()) {
            return findMemberUserIds(groupId, c);
        }
    }

    /**
     * Lấy danh sách ID người dùng của nhóm trong Transaction.
     *
     * @author QuynhDNHE194681
     */
    public List<Integer> findMemberUserIds(int groupId, Connection c) throws SQLException {
        List<Integer> list = new ArrayList<>();
        String q = "SELECT user_id FROM group_students WHERE group_id = ? ORDER BY user_id";
        try (PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, groupId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    list.add(r.getInt("user_id"));
                }
            }
        }
        return list;
    }

    /**
     * Lấy ánh xạ student_id -> group_name cho các sinh viên đã thuộc nhóm khác trong CÙNG bài tập (Assignment).
     *
     * @author QuynhDNHE194681
     */
    public Map<Integer, String> findOtherGroupMembershipsForAssignment(int classId, Integer currentGroupId, int assignmentId) throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        String q = "SELECT gs.user_id, g.group_name " +
                "FROM group_students gs " +
                "JOIN groups g ON g.group_id = gs.group_id " +
                "JOIN assignment_scopes asco ON asco.group_id = g.group_id " +
                "WHERE g.class_id = ? AND asco.assignment_id = ? AND UPPER(gs.status) = 'ACTIVE' " +
                (currentGroupId != null && currentGroupId > 0 ? "AND g.group_id <> ? " : "");
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            p.setInt(2, assignmentId);
            if (currentGroupId != null && currentGroupId > 0) {
                p.setInt(3, currentGroupId);
            }
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    map.put(r.getInt("user_id"), r.getString("group_name"));
                }
            }
        }
        return map;
    }

    /**
     * Lấy danh sách ClassStudentDTO chi tiết của các thành viên trong một nhóm.
     *
     * @author QuynhDNHE194681
     */
    public List<ClassStudentDTO> findStudentsByGroup(int groupId) throws SQLException {
        String q = "SELECT g.class_id, gs.user_id AS student_id, " +
                "u.username, u.full_name, u.email, " +
                "gs.status AS enrollment_status, u.status AS user_status " +
                "FROM group_students gs " +
                "JOIN users u ON u.user_id = gs.user_id " +
                "JOIN groups g ON g.group_id = gs.group_id " +
                "WHERE gs.group_id = ? " +
                "ORDER BY u.username";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, groupId);
            try (ResultSet r = p.executeQuery()) {
                List<ClassStudentDTO> list = new ArrayList<>();
                while (r.next()) {
                    int studentId = r.getInt("student_id");
                    list.add(new ClassStudentDTO(
                            studentId,
                            r.getInt("class_id"),
                            studentId,
                            r.getString("username"),
                            r.getString("full_name"),
                            r.getString("email"),
                            r.getString("enrollment_status"),
                            r.getString("user_status")
                    ));
                }
                return list;
            }
        }
    }

    /**
     * Lấy ánh xạ studentId -> danh sách tên các nhóm (kèm tên assignment) mà sinh viên tham gia trong lớp.
     * Ví dụ: "Group 1 (BTVN)" hoặc "Group 2 (Class-wide)".
     *
     * @author QuynhDNHE194681
     */
    public Map<Integer, List<String>> findStudentGroupMapByClass(int classId) throws SQLException {
        ensureGlobalStatusSync();
        syncGroupStatusesWithAssignments(classId, null);
        String q = "SELECT gs.user_id AS student_id, g.group_name, a.title AS assignment_title " +
                "FROM group_students gs " +
                "JOIN groups g ON g.group_id = gs.group_id " +
                "LEFT JOIN assignment_scopes asco ON asco.group_id = g.group_id AND asco.scope_type = 'GROUP' " +
                "LEFT JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "WHERE g.class_id = ? " +
                "ORDER BY a.title NULLS LAST, g.group_name";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                Map<Integer, List<String>> map = new HashMap<>();
                while (r.next()) {
                    int studentId = r.getInt("student_id");
                    String gName = r.getString("group_name");
                    String asgTitle = r.getString("assignment_title");
                    String label = (asgTitle != null && !asgTitle.isBlank())
                            ? gName + " (" + asgTitle + ")"
                            : gName + " (Class-wide)";
                    map.computeIfAbsent(studentId, k -> new ArrayList<>()).add(label);
                }
                return map;
            }
        }
    }

    /**
     * Lấy danh sách nhóm (kèm thông tin assignment) mà một sinh viên cụ thể tham gia trong một lớp.
     * Mỗi phần tử là: [groupName, groupStatus, assignmentTitle (nullable), assignmentId (nullable)]
     * Dùng để hiển thị nhóm phân theo bài Assignment ở student-detail.
     *
     * @author QuynhDNHE194681
     */
    public List<Map<String, Object>> findGroupsOfStudentInClass(int classId, int studentId) throws SQLException {
        ensureGlobalStatusSync();
        syncGroupStatusesWithAssignments(classId, null);
        String q = "SELECT g.group_id, g.group_name, g.status AS group_status, " +
                "a.assignment_id, a.title AS assignment_title " +
                "FROM group_students gs " +
                "JOIN groups g ON g.group_id = gs.group_id " +
                "LEFT JOIN assignment_scopes asco ON asco.group_id = g.group_id AND asco.scope_type = 'GROUP' " +
                "LEFT JOIN assignments a ON a.assignment_id = asco.assignment_id " +
                "WHERE g.class_id = ? AND gs.user_id = ? " +
                "ORDER BY a.title NULLS LAST, g.group_name";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("groupId", r.getInt("group_id"));
                    row.put("groupName", r.getString("group_name"));
                    row.put("groupStatus", r.getString("group_status"));
                    int asgId = r.getInt("assignment_id");
                    row.put("assignmentId", r.wasNull() ? null : asgId);
                    row.put("assignmentTitle", r.getString("assignment_title"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    /**
     * Ánh xạ dòng ResultSet sang thực thể Group.
     *
     * @author QuynhDNHE194681
     */
    private Group map(ResultSet r) throws SQLException {
        Group x = new Group();
        x.setGroupId(r.getInt("group_id"));
        x.setClassId(r.getInt("class_id"));
        x.setGroupName(r.getString("group_name"));
        x.setDescription(r.getString("description"));
        x.setStatus(r.getString("status"));
        try {
            x.setMemberCount(r.getInt("member_count"));
        } catch (SQLException ignored) {}
        return x;
    }

    /**
     * Lay map cac studentId da co nhom theo tung assignmentId trong lop:
     * Map<assignmentId, Map<studentId, groupName>>
     */
    public Map<Integer, Map<Integer, String>> findAssignmentStudentGroupMap(int classId) throws SQLException {
        String q = "SELECT asco.assignment_id, gs.user_id AS student_id, g.group_name " +
                "FROM group_students gs " +
                "JOIN groups g ON g.group_id = gs.group_id " +
                "JOIN assignment_scopes asco ON asco.group_id = g.group_id AND asco.scope_type = 'GROUP' " +
                "WHERE g.class_id = ? AND UPPER(gs.status) = 'ACTIVE' " +
                "ORDER BY asco.assignment_id, gs.user_id";
        Map<Integer, Map<Integer, String>> result = new HashMap<>();
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, classId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    int asgId = r.getInt("assignment_id");
                    int stuId = r.getInt("student_id");
                    String gName = r.getString("group_name");
                    result.computeIfAbsent(asgId, k -> new HashMap<>()).put(stuId, gName);
                }
            }
        }
        return result;
    }
}
