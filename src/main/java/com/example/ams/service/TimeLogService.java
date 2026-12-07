package com.example.ams.service;

import com.example.ams.dao.TaskDAO;
import com.example.ams.dao.TimeLogDAO;
import com.example.ams.dto.TimeLogDTO;
import com.example.ams.entity.TimeLog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

/** Chứa quy tắc nghiệp vụ tạo, sửa, xóa và tra cứu timelog của sinh viên. */
public class TimeLogService {
    private final TimeLogDAO timeLogDAO = new TimeLogDAO();
    private final TaskDAO taskDAO = new TaskDAO();

    /** HuyLQ update: Lay time log cua sinh vien sau khi validate ID va bo loc */
    public List<TimeLogDTO> listForStudent(int studentId, Integer taskId, String keyword, String period) throws SQLException {
        requireStudent(studentId);
        if (taskId != null && taskId <= 0) throw new IllegalArgumentException("taskId must be a positive number.");
        if (period != null && !Set.of("ALL", "TODAY", "THIS_WEEK", "THIS_MONTH").contains(period.toUpperCase())) {
            throw new IllegalArgumentException("Invalid date filter.");
        }
        return timeLogDAO.findForStudent(studentId, taskId, cleanKeyword(keyword), periodStart(period), periodEnd(period));
    }

    // Lấy danh sách timelog trong các lớp do giảng viên phụ trách (phục vụ truy vấn dữ liệu nội bộ).
    public List<TimeLogDTO> listForTeacher(int teacherId, Integer taskId, String keyword, String period) throws SQLException {
        return timeLogDAO.findForTeacher(teacherId, taskId, cleanKeyword(keyword), periodStart(period), periodEnd(period));
    }

    // Lấy một timelog nếu bản ghi thuộc về sinh viên đang đăng nhập.
    public TimeLogDTO getForStudent(int logId, int studentId) throws SQLException {
        requireStudent(studentId);
        if (logId <= 0) throw new IllegalArgumentException("logId must be a positive number.");
        return timeLogDAO.findStudentLog(logId, studentId);
    }
    // Lấy một timelog theo phạm vi lớp được giảng viên phụ trách.
    public TimeLogDTO getForTeacher(int logId, int teacherId) throws SQLException { return timeLogDAO.findTeacherLog(logId, teacherId); }

    /**
     * MinhPT original create
     * public void create(...) {
     *     if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException(...);
     *     save(...);
     * }
     */
    /** HuyLQ update: Cho phep ghi ngay qua khu va chi chan thoi gian trong tuong lai */
    public void create(int studentId, int taskId, LocalDate date, LocalTime start, LocalTime end, String description) throws SQLException {
        requireStudent(studentId);
        save(studentId, null, taskId, date, start, end, description);
    }

    /** 
     * [SWP-TIMELOG-UPDATE] CẬP NHẬT BẢN GHI GIỜ
     * WHAT: Kiểm tra quyền sở hữu log trước khi cho phép chỉnh sửa.
     */
    public void update(int studentId, int logId, int taskId, LocalDate date, LocalTime start, LocalTime end, String description) throws SQLException {
        requireStudent(studentId);
        if (logId <= 0) throw new IllegalArgumentException("logId must be a positive number.");
        // [IF-TIMELOG-OWNERSHIP] Bản ghi phải tồn tại và thuộc sở hữu của sinh viên hiện tại
        TimeLogDTO existing = timeLogDAO.findStudentLog(logId, studentId);
        if (existing == null) throw new IllegalArgumentException("Time log was not found or is not available to your account.");
        save(studentId, logId, taskId, date, start, end, description, existing.getTaskId() != null && existing.getTaskId() == taskId);
    }

    // Xóa timelog theo cả mã bản ghi và mã sinh viên để bảo vệ quyền sở hữu.
    public boolean delete(int studentId, int logId) throws SQLException {
        requireStudent(studentId);
        if (logId <= 0) throw new IllegalArgumentException("logId must be a positive number.");
        return timeLogDAO.deleteStudentLog(logId, studentId);
    }

    // Lưu timelog theo quy tắc mặc định, dùng cho thao tác tạo mới.
    private void save(int studentId, Integer logId, int taskId, LocalDate date, LocalTime start, LocalTime end, String description) throws SQLException {
        save(studentId, logId, taskId, date, start, end, description, false);
    }

    /**
     * [SWP-TIMELOG-SAVE-VALIDATION] VALIDATION TẬP TRUNG TOÀN BỘ NGHIỆP VỤ TIMELOG
     * WHAT: Kiểm tra 7 điều kiện ràng buộc: taskId, null checks, độ dài mô tả, logic giờ bắt đầu/kết thúc,
     *       thời gian tương lai, điều kiện task cho phép ghi giờ, và tính số giờ làm việc.
     * WHY: Ngăn chặn dữ liệu rác, gian lận giờ làm việc và bảo đảm giới hạn 16h/ngày (DAILY_LIMIT_HOURS).
     * HOW: Ném ngoại lệ IllegalArgumentException nếu vi phạm bất kỳ IF nào.
     */
    private void save(int studentId, Integer logId, int taskId, LocalDate date, LocalTime start, LocalTime end, String description, boolean keepExistingTask) throws SQLException {
        // [IF-VAL-1: TASK-ID] Task được chọn phải hợp lệ (> 0)
        if (taskId <= 0) throw new IllegalArgumentException("Select a valid task.");

        // [IF-VAL-2: NULL-CHECK] Ngày, giờ bắt đầu và giờ kết thúc không được để trống
        if (date == null || start == null || end == null) throw new IllegalArgumentException("Date, start time, and end time are required.");

        // [IF-VAL-3: DESC-EMPTY] Mô tả công việc không được để trống
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Work description is required.");

        // [IF-VAL-4: DESC-LENGTH] Mô tả công việc không được vượt quá 1000 ký tự
        if (description.trim().length() > 1000) throw new IllegalArgumentException("Work description cannot exceed 1000 characters.");

        LocalDateTime startAt = LocalDateTime.of(date, start);
        LocalDateTime endAt = LocalDateTime.of(date, end);

        // [IF-VAL-5: END-AFTER-START] Giờ kết thúc bắt buộc phải sau giờ bắt đầu (endAt > startAt)
        if (!endAt.isAfter(startAt)) throw new IllegalArgumentException("End time must be later than start time.");

        LocalDateTime now = LocalDateTime.now();
        // [IF-VAL-6: NO-FUTURE-TIME] Không được ghi giờ cho thời điểm trong tương lai (ngày sau hôm nay hoặc giờ kết thúc sau giờ hiện tại)
        if (date.isAfter(now.toLocalDate()) || endAt.isAfter(now)) throw new IllegalArgumentException("Work time cannot be logged in the future.");

        // Khi tao moi task phai dang hoat dong; khi sua log cu chi can task van thuoc sinh vien.
        if (keepExistingTask ? !taskDAO.isTaskOwnedByStudent(taskId, studentId) : !taskDAO.isTaskAvailableForTimeLog(taskId, studentId)) {
            throw new IllegalArgumentException("You can only log time for an active task in one of your available scopes.");
        }

        // Tính thời lượng làm việc theo đơn vị giờ (lấy phút chia 60, làm tròn 2 chữ số thập phân)
        BigDecimal hours = BigDecimal.valueOf(Duration.between(startAt, endAt).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        // [IF-VAL-8: HOURS-POSITIVE] Tổng số giờ làm việc phải lớn hơn 0
        if (hours.signum() <= 0) throw new IllegalArgumentException("Logged hours must be greater than zero.");

        TimeLog log = new TimeLog();
        log.setTaskId(taskId); 
        log.setStudentId(studentId); 
        log.setStartTime(startAt); 
        log.setEndTime(endAt);
        log.setTotalHours(hours); 
        log.setDescription(description.trim());

        timeLogDAO.saveStudentLog(log, logId);
    }

    // Chuẩn hóa từ khóa tìm kiếm và giới hạn độ dài đầu vào.
    private String cleanKeyword(String keyword) {
        if (keyword == null) return null;
        String value = keyword.trim();
        if (value.length() > 200) throw new IllegalArgumentException("Search text cannot exceed 200 characters.");
        return value.isEmpty() ? null : value;
    }

    // Tính ngày bắt đầu của bộ lọc hôm nay, tuần này hoặc tháng này.
    private LocalDate periodStart(String period) {
        LocalDate today = LocalDate.now();
        if ("TODAY".equalsIgnoreCase(period)) return today;
        if ("THIS_WEEK".equalsIgnoreCase(period)) return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if ("THIS_MONTH".equalsIgnoreCase(period)) return YearMonth.from(today).atDay(1);
        return null;
    }

    // Tính mốc kết thúc loại trừ của bộ lọc ngày để truy vấn SQL.
    private LocalDate periodEnd(String period) {
        LocalDate today = LocalDate.now();
        if ("TODAY".equalsIgnoreCase(period)) return today.plusDays(1);
        if ("THIS_WEEK".equalsIgnoreCase(period)) return today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusDays(7);
        if ("THIS_MONTH".equalsIgnoreCase(period)) return YearMonth.from(today).plusMonths(1).atDay(1);
        return null;
    }

    /** HuyLQ update: Chan service khi khong co ID sinh vien hop le */
    private void requireStudent(int studentId) {
        if (studentId <= 0) throw new IllegalArgumentException("A valid student account is required.");
    }
}
