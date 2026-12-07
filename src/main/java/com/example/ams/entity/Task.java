package com.example.ams.entity;

/** Đại diện cho một task được lưu trong bảng tasks của cơ sở dữ liệu. */
public class Task {

    private Integer taskId;
    private Integer assignmentId;
    private String taskName;
    private String description;
    private String status;
    private Integer displayOrder;

    /** Khởi tạo entity task rỗng để DAO hoặc service thiết lập dữ liệu. */
    public Task() {}

    /** Lấy giá trị thuộc tính TaskId của entity task. */
    public Integer getTaskId() {
        return taskId;
    }

    /** Gán giá trị cho thuộc tính TaskId của entity task. */
    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    /** Lấy giá trị thuộc tính AssignmentId của entity task. */
    public Integer getAssignmentId() {
        return assignmentId;
    }

    /** Gán giá trị cho thuộc tính AssignmentId của entity task. */
    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    /** Lấy giá trị thuộc tính TaskName của entity task. */
    public String getTaskName() {
        return taskName;
    }

    /** Gán giá trị cho thuộc tính TaskName của entity task. */
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    /** Lấy giá trị thuộc tính Description của entity task. */
    public String getDescription() {
        return description;
    }

    /** Gán giá trị cho thuộc tính Description của entity task. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Lấy giá trị thuộc tính Status của entity task. */
    public String getStatus() {
        return status;
    }

    /** Gán giá trị cho thuộc tính Status của entity task. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy giá trị thuộc tính DisplayOrder của entity task. */
    public Integer getDisplayOrder() {
        return displayOrder;
    }

    /** Gán giá trị cho thuộc tính DisplayOrder của entity task. */
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
