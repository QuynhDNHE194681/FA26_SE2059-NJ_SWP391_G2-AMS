package com.example.ams.dto;

public class TaskFormDTO {

    private Integer taskId;
    private Integer assignmentId;
    private String taskName;
    private String description;
    private String status;

    /** Khởi tạo biểu mẫu task rỗng để nhận dữ liệu từ request. */
    public TaskFormDTO() {}

    /** Khởi tạo biểu mẫu task với các giá trị nhận từ biểu mẫu giao diện. */
    public TaskFormDTO(Integer taskId, Integer assignmentId, String taskName, String description, String status) {
        this.taskId = taskId;
        this.assignmentId = assignmentId;
        this.taskName = taskName;
        this.description = description;
        this.status = status;
    }

    /** Lấy giá trị thuộc tính TaskId của biểu mẫu task. */
    public Integer getTaskId() {
        return taskId;
    }

    /** Gán giá trị cho thuộc tính TaskId của biểu mẫu task. */
    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    /** Lấy giá trị thuộc tính AssignmentId của biểu mẫu task. */
    public Integer getAssignmentId() {
        return assignmentId;
    }

    /** Gán giá trị cho thuộc tính AssignmentId của biểu mẫu task. */
    public void setAssignmentId(Integer assignmentId) {
        this.assignmentId = assignmentId;
    }

    /** Lấy giá trị thuộc tính TaskName của biểu mẫu task. */
    public String getTaskName() {
        return taskName;
    }

    /** Gán giá trị cho thuộc tính TaskName của biểu mẫu task. */
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    /** Lấy giá trị thuộc tính Description của biểu mẫu task. */
    public String getDescription() {
        return description;
    }

    /** Gán giá trị cho thuộc tính Description của biểu mẫu task. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Lấy giá trị thuộc tính Status của biểu mẫu task. */
    public String getStatus() {
        return status;
    }

    /** Gán giá trị cho thuộc tính Status của biểu mẫu task. */
    public void setStatus(String status) {
        this.status = status;
    }
}
