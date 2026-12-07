package com.example.ams.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** DTO hiển thị timelog cùng thông tin task, lớp và nhóm liên quan. */
public class TimeLogDTO {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private Integer timeLogId;
    private Integer taskId;
    private Integer studentId;
    private Integer displayOrder;
    private String studentName;
    private String taskName;
    private String assignmentTitle;
    private String className;
    private String groupName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal totalHours;
    private String description;

    // Lấy mã timelog để tạo liên kết xem chi tiết hoặc chỉnh sửa.
    public Integer getTimeLogId() { return timeLogId; }
    // Gán mã timelog khi ánh xạ dữ liệu truy vấn.
    public void setTimeLogId(Integer timeLogId) { this.timeLogId = timeLogId; }
    // Lấy mã task liên kết với timelog.
    public Integer getTaskId() { return taskId; }
    // Gán mã task liên kết với timelog.
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    // Lấy mã sinh viên tạo timelog.
    public Integer getStudentId() { return studentId; }
    // Gán mã sinh viên tạo timelog.
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    // Lấy thứ tự hiển thị của task trong danh sách.
    public Integer getDisplayOrder() { return displayOrder; }
    // Gán thứ tự hiển thị của task.
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    // Lấy tên sinh viên liên quan đến timelog.
    public String getStudentName() { return studentName; }
    // Gán tên sinh viên liên quan đến timelog.
    public void setStudentName(String studentName) { this.studentName = studentName; }
    // Lấy tên task được ghi giờ.
    public String getTaskName() { return taskName; }
    // Gán tên task được ghi giờ.
    public void setTaskName(String taskName) { this.taskName = taskName; }
    // Lấy tiêu đề assignment chứa task.
    public String getAssignmentTitle() { return assignmentTitle; }
    // Gán tiêu đề assignment chứa task.
    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }
    // Lấy tên lớp liên quan đến task.
    public String getClassName() { return className; }
    // Gán tên lớp liên quan đến task.
    public void setClassName(String className) { this.className = className; }
    // Lấy tên nhóm nếu task thuộc một nhóm.
    public String getGroupName() { return groupName; }
    // Gán tên nhóm liên quan đến task.
    public void setGroupName(String groupName) { this.groupName = groupName; }
    // Lấy thời điểm bắt đầu của phiên làm.
    public LocalDateTime getStartTime() { return startTime; }
    // Gán thời điểm bắt đầu của phiên làm.
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    // Lấy thời điểm kết thúc của phiên làm.
    public LocalDateTime getEndTime() { return endTime; }
    // Gán thời điểm kết thúc của phiên làm.
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    // Lấy tổng số giờ làm đã ghi nhận.
    public BigDecimal getTotalHours() { return totalHours; }
    // Gán tổng số giờ làm đã ghi nhận.
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }
    // Lấy mô tả công việc của timelog.
    public String getDescription() { return description; }
    // Gán mô tả công việc của timelog.
    public void setDescription(String description) { this.description = description; }

    // Định dạng ngày làm theo mẫu ngày/tháng/năm để hiển thị trong bảng.
    public String getWorkDateText() { return startTime == null ? "" : startTime.format(DATE_FORMAT); }
    // Định dạng giờ bắt đầu theo mẫu 24 giờ.
    public String getStartTimeText() { return startTime == null ? "" : startTime.format(TIME_FORMAT); }
    // Định dạng giờ kết thúc theo mẫu 24 giờ.
    public String getEndTimeText() { return endTime == null ? "" : endTime.format(TIME_FORMAT); }
    // Định dạng thời điểm bắt đầu theo chuẩn phù hợp với input datetime-local.
    public String getStartDateTimeInput() { return startTime == null ? "" : startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")); }
    // Trả ngày bắt đầu theo chuẩn yyyy-MM-dd để nạp vào input date.
    public String getStartDateInput() { return startTime == null ? "" : startTime.toLocalDate().toString(); }
    // Trả giờ bắt đầu theo chuẩn HH:mm để nạp vào input time.
    public String getStartTimeInput() { return startTime == null ? "" : startTime.toLocalTime().format(TIME_FORMAT); }
    // Trả giờ kết thúc theo chuẩn HH:mm để nạp vào input time.
    public String getEndTimeInput() { return endTime == null ? "" : endTime.toLocalTime().format(TIME_FORMAT); }
    // Ghép tên nhóm và lớp, hoặc chỉ tên lớp nếu task không thuộc nhóm.
    public String getScopeName() {
        if (groupName != null && !groupName.isBlank()) return groupName + (className == null ? "" : " · " + className);
        return className == null ? "" : className;
    }
}
