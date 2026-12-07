package com.example.ams.entity;

public class AuditLog {
    private Integer auditLogId;
    private Integer userId;
    private String action;
    private String targetEntity;
    private Integer targetId;
    private String detail;
    private java.sql.Timestamp createdAt;

    public AuditLog() {}

    public Integer getAuditLogId() { return auditLogId; }
    public void setAuditLogId(Integer auditLogId) { this.auditLogId = auditLogId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetEntity() { return targetEntity; }
    public void setTargetEntity(String targetEntity) { this.targetEntity = targetEntity; }
    public Integer getTargetId() { return targetId; }
    public void setTargetId(Integer targetId) { this.targetId = targetId; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
}
