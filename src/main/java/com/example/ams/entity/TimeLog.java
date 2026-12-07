package com.example.ams.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Entity ánh xạ một bản ghi trong bảng TIME_LOG. */
public class TimeLog {
    private Integer timeLogId;
    private Integer taskId;
    private Integer studentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal totalHours;
    private String description;

    // Tạo entity timelog rỗng trước khi gán dữ liệu để lưu.
    public TimeLog() {}

    // Lấy mã định danh của bản ghi timelog.
    public Integer getTimeLogId() { return timeLogId; }
    // Gán mã định danh cho bản ghi timelog.
    public void setTimeLogId(Integer timeLogId) { this.timeLogId = timeLogId; }
    // Lấy mã task gắn với timelog.
    public Integer getTaskId() { return taskId; }
    // Gán mã task cho timelog.
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    // Lấy mã sinh viên sở hữu timelog.
    public Integer getStudentId() { return studentId; }
    // Gán mã sinh viên sở hữu timelog.
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    // Lấy thời điểm bắt đầu làm việc.
    public LocalDateTime getStartTime() { return startTime; }
    // Gán thời điểm bắt đầu làm việc.
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    // Lấy thời điểm kết thúc làm việc.
    public LocalDateTime getEndTime() { return endTime; }
    // Gán thời điểm kết thúc làm việc.
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    // Lấy tổng số giờ đã ghi nhận.
    public BigDecimal getTotalHours() { return totalHours; }
    // Gán tổng số giờ đã tính cho timelog.
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }
    // Lấy mô tả công việc trong phiên làm.
    public String getDescription() { return description; }
    // Gán mô tả công việc trong phiên làm.
    public void setDescription(String description) { this.description = description; }
}
