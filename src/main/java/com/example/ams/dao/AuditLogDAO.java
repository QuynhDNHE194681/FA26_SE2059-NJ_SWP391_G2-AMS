package com.example.ams.dao;

import com.example.ams.entity.AuditLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AuditLogDAO extends BaseDAO {

    public int save(AuditLog log) throws SQLException {
        String query = "INSERT INTO audit_logs (user_id, action, target_entity, target_id, detail) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, log.getUserId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getTargetEntity());
            ps.setObject(4, log.getTargetId());
            ps.setString(5, log.getDetail());
            return insertData(ps);
        }
    }
}

