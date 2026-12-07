package com.example.ams.dao;

import com.example.ams.dto.ActivityDTO;
import com.example.ams.dto.AdminDashboardDTO;

import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardDAO extends BaseDAO {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AdminDashboardDTO loadStats() throws SQLException {
        String q = """
                SELECT
                  (SELECT COUNT(*) FROM users)                                              AS total_users,
                  (SELECT COUNT(*) FROM users WHERE status = 'ACTIVE')                      AS active_users,
                  (SELECT COUNT(*) FROM users
                     WHERE created_at >= NOW() - INTERVAL '30 days')                        AS new_users,
                  (SELECT COUNT(*) FROM settings WHERE type = 'SUBJECT')                    AS total_subjects,
                  (SELECT COUNT(DISTINCT category) FROM settings
                     WHERE type = 'SUBJECT' AND category IS NOT NULL AND category <> '')    AS categories,
                  (SELECT COUNT(*) FROM assignment_templates)                               AS total_templates,
                  (SELECT COUNT(*) FROM assignment_templates t
                     WHERE EXISTS (SELECT 1 FROM assignments a
                                   WHERE a.template_id = t.template_id))                    AS used_templates,
                  (SELECT COUNT(*) FROM classes)                                            AS total_classes,
                  (SELECT COUNT(*) FROM classes WHERE UPPER(status) = 'ACTIVE')             AS active_classes,
                  (SELECT COUNT(*) FROM submissions)                                        AS total_submissions
                """;
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(q);
                ResultSet r = p.executeQuery()) {
            r.next();

            long totalUsers = r.getLong("total_users");
            long newUsers = r.getLong("new_users");
            long before = totalUsers - newUsers;
            Integer growth = before > 0 ? (int) Math.round(newUsers * 100.0 / before) : null;

            long totalTemplates = r.getLong("total_templates");
            long usedTemplates = r.getLong("used_templates");
            int usage = totalTemplates > 0 ? (int) Math.round(usedTemplates * 100.0 / totalTemplates) : 0;

            return new AdminDashboardDTO(
                    totalUsers,
                    r.getLong("active_users"),
                    growth,
                    r.getLong("total_subjects"),
                    r.getLong("categories"),
                    totalTemplates,
                    usage,
                    r.getLong("total_classes"),
                    r.getLong("active_classes"),
                    r.getLong("total_submissions"));
        }
    }

    public List<ActivityDTO> findRecentActivities(int limit) throws SQLException {
        return findActivities(0, limit);
    }

    public long countActivities() throws SQLException {
        String q = "SELECT COUNT(*) FROM audit_logs";
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(q);
                ResultSet r = p.executeQuery()) {
            r.next();
            return r.getLong(1);
        }
    }

    public List<ActivityDTO> findActivities(int offset, int limit) throws SQLException {
        String q = "SELECT a.created_at, a.action, COALESCE(u.username, 'system') AS username, a.detail "
                + "FROM audit_logs a LEFT JOIN users u ON u.user_id = a.user_id "
                + "ORDER BY a.created_at DESC, a.audit_log_id DESC LIMIT ? OFFSET ?";
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, limit);
            p.setInt(2, Math.max(0, offset));
            try (ResultSet r = p.executeQuery()) {
                List<ActivityDTO> list = new ArrayList<>();
                while (r.next()) {
                    Timestamp t = r.getTimestamp("created_at");
                    list.add(new ActivityDTO(
                            t == null ? "" : t.toLocalDateTime().format(TIME),
                            r.getString("action"),
                            r.getString("username"),
                            r.getString("detail")));
                }
                return list;
            }
        }
    }
}
