package com.example.ams.dto;

import java.time.LocalDateTime;

public class TaskDTO {

    private Integer taskId;
    private boolean accessWritable;

    /** HuyLQ update: Gan quyen thuc hien task tu assignment va ghi danh */
    public void setAccessWritable(boolean value) {
        accessWritable = value;
    }

    private Integer assignmentId;
    private String taskName;
    private String description;
    private String status;
    private Integer displayOrder;
    private String assignmentTitle;
    private String className;
    private String groupName;
    private Double totalLoggedHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int classId;
    private int subjectId;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private LocalDateTime latestSubmissionAt;
    private String assignmentStatus;

    /** HuyLQ update: Metadata phuc vu loc lop mon va hien thi thoi han */
    public int getClassId() {
        return classId;
    }

    public void setClassId(int value) {
        classId = value;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int value) {
        subjectId = value;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime value) {
        startDate = value;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime value) {
        dueDate = value;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime value) {
        completedAt = value;
    }

    /** HuyLQ update: Moc nop gan nhat cua assignment */
    public LocalDateTime getLatestSubmissionAt() {
        return latestSubmissionAt;
    }

    public void setLatestSubmissionAt(LocalDateTime value) {
        latestSubmissionAt = value;
    }

    public void setAssignmentStatus(String value) {
        assignmentStatus = value;
    }

    /** HuyLQ update: Mau trang thai tinh theo thoi gian bai tap va trang thai task */
    public String getAvailability() {
        if ("COMPLETED".equalsIgnoreCase(status)) return "COMPLETED";
        LocalDateTime now = LocalDateTime.now();
        if (dueDate != null && now.isAfter(dueDate)) return "OVERDUE";
        if (startDate != null && now.isBefore(startDate)) return "NOT_STARTED";
        if (!isWritable()) return "CLOSED";
        return "AVAILABLE";
    }

    /** HuyLQ update: Chi mo thao tac trong khoang thoi gian assignment cho phep */
    public boolean isWritable() {
        LocalDateTime now = LocalDateTime.now();
        return (
            accessWritable &&
            ("ACTIVE".equalsIgnoreCase(assignmentStatus) || "PUBLISHED".equalsIgnoreCase(assignmentStatus)) &&
            (startDate == null || !now.isBefore(startDate)) &&
            (dueDate == null || !now.isAfter(dueDate))
        );
    }

    /** Khởi tạo DTO rỗng để DAO gán các cột truy vấn được. */
    public TaskDTO() {}

    /** Lấy giá trị thuộc tính TaskId của task DTO. */
    public Integer getTaskId() {
        return taskId;
    }

    /** Gán giá trị cho thuộc tính TaskId của task DTO. */
    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    /** Lấy giá trị thuộc tính AssignmentId của task DTO. */
    public Integer getAssignmentId() {
        return assignmentId;
    }

    /** Gán giá trị cho thuộc tính AssignmentId của task DTO. */
    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    /** Lấy giá trị thuộc tính TaskName của task DTO. */
    public String getTaskName() {
        return taskName;
    }

    /** Gán giá trị cho thuộc tính TaskName của task DTO. */
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    /** Lấy giá trị thuộc tính Description của task DTO. */
    public String getDescription() {
        return description;
    }

    /** Gán giá trị cho thuộc tính Description của task DTO. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Lấy giá trị thuộc tính Status của task DTO. */
    public String getStatus() {
        return status;
    }

    /** Gán giá trị cho thuộc tính Status của task DTO. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy giá trị thuộc tính DisplayOrder của task DTO. */
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /** Gán giá trị cho thuộc tính DisplayOrder của task DTO. */
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    /** Lấy giá trị thuộc tính AssignmentTitle của task DTO. */
    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    /** Gán giá trị cho thuộc tính AssignmentTitle của task DTO. */
    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    /** Lấy giá trị thuộc tính ClassName của task DTO. */
    public String getClassName() {
        return className;
    }

    /** Gán giá trị cho thuộc tính ClassName của task DTO. */
    public void setClassName(String className) {
        this.className = className;
    }

    /** Lấy giá trị thuộc tính GroupName của task DTO. */
    public String getGroupName() {
        return groupName;
    }

    /** Gán giá trị cho thuộc tính GroupName của task DTO. */
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    /** Lấy giá trị thuộc tính TotalLoggedHours của task DTO. */
    public Double getTotalLoggedHours() {
        return totalLoggedHours;
    }

    /** Gán giá trị cho thuộc tính TotalLoggedHours của task DTO. */
    public void setTotalLoggedHours(Double totalLoggedHours) {
        this.totalLoggedHours = totalLoggedHours;
    }

    /** Lấy giá trị thuộc tính CreatedAt của task DTO. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gán giá trị cho thuộc tính CreatedAt của task DTO. */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Lấy giá trị thuộc tính UpdatedAt của task DTO. */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** Gán giá trị cho thuộc tính UpdatedAt của task DTO. */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** HuyLQ update: Hien thi ten assignment va lop cua task */
    public String getAssignmentDisplayName() {
        return assignmentTitle == null
            ? "Assignment #" + assignmentId
            : assignmentTitle + (className == null ? "" : " (" + className + ")");
    }
}
