package com.example.ams.service;

import com.example.ams.dao.TaskDAO;
import com.example.ams.dto.TaskDTO;
import com.example.ams.dto.TaskFormDTO;
import com.example.ams.entity.Task;
import com.example.ams.util.StudentWorkflowValidationUtil;
import java.util.List;

public class TaskService {

    public static final TaskService INSTANCE = new TaskService();

    private final TaskDAO taskDAO;

    /** Khởi tạo service với TaskDAO mặc định để đọc và ghi dữ liệu task. */
    public TaskService() {
        this(new TaskDAO());
    }

    /** Khởi tạo service với DAO được truyền vào, thường dùng để thay thế DAO khi kiểm thử. */
    public TaskService(TaskDAO taskDAO) {
        this.taskDAO = taskDAO;
    }

    /** HuyLQ update: Lay task cua sinh vien sau khi kiem tra tat ca bo loc dau vao */
    public List<TaskDTO> getTasksByStudent(int studentId, Integer assignmentId, String status, String keyword) {
        requireStudent(studentId);
        if (assignmentId != null && assignmentId <= 0) {
            throw new IllegalArgumentException("assignmentId must be a positive number.");
        }
        return taskDAO.findTasksWithFilter(
            studentId,
            assignmentId,
            StudentWorkflowValidationUtil.taskStatus(status),
            StudentWorkflowValidationUtil.keyword(keyword)
        );
    }

    // Lấy task chưa hoàn thành và còn được phép ghi timelog cho sinh viên.
    public List<TaskDTO> getTasksAvailableForTimeLogging(int studentId) {
        return taskDAO
            .findTasksWithFilter(studentId, null, null, null)
            .stream()
            .filter(
                task -> "PENDING".equalsIgnoreCase(task.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(task.getStatus())
            )
            .filter(task -> task.getTaskId() != null && taskDAO.isTaskAvailableForTimeLog(task.getTaskId(), studentId))
            .toList();
    }

    /** Lấy entity task theo ID; phương thức này không tự kiểm tra quyền truy cập theo người dùng. */
    public Task getTaskDetail(int taskId) {
        return taskDAO.findById(taskId);
    }

    /** HuyLQ update: Chi Teacher duoc tao sua noi dung task */
    public String createOrUpdateTask(TaskFormDTO form, int studentId) {
        requireStudent(studentId);
        return "Only the teacher can create or edit assigned tasks.";
    }

    /** HuyLQ update: Chuyen trang thai mot chieu cho task cua chinh sinh vien */
    public String advanceTaskStatus(int taskId, int studentId) {
        requireStudent(studentId);
        if (taskId <= 0) return "A valid task ID is required.";
        if (!taskDAO.isTaskWritableToStudent(taskId, studentId) || !taskDAO.isTaskOwnedByStudent(taskId, studentId)) {
            return "This task is not available to your account or its assignment is unavailable.";
        }

        Task current = taskDAO.findById(taskId);
        // [IF-STATUS-2: EXISTENCE] Task phải tồn tại trong CSDL
        if (current == null) {
            return "Task not found.";
        }

        String curStatus = current.getStatus() != null ? current.getStatus().trim().toUpperCase() : "";
        String nextStatus;

        // [SWITCH-STATUS: GBR-01 LOGIC] Quy tắc chuyển trạng thái 1 chiều
        switch (curStatus) {
            case "PENDING":
                nextStatus = "IN_PROGRESS"; // Bắt đầu làm việc
                break;
            case "IN_PROGRESS":
                nextStatus = "COMPLETED"; // Hoàn thành task
                break;
            case "COMPLETED":
                // [GBR-01] Đã hoàn thành thì KHÔNG ĐƯỢC PHÉP thay đổi hay quay lui nữa
                return "Task is already COMPLETED. GBR-01 forbids reverting or modifying status.";
            default:
                return "Task has an invalid status and cannot be advanced.";
        }

        boolean ok = taskDAO.updateOwnedStatus(taskId, studentId, curStatus, nextStatus);
        return ok ? null : "Failed to update status.";
    }

    /** HuyLQ update: Sinh vien khong duoc xoa task do Teacher giao */
    public String deleteTask(int taskId, int studentId) {
        requireStudent(studentId);
        return "Only the teacher can delete assigned tasks.";
    }

    /** HuyLQ update: Chan service khi khong co ID sinh vien hop le */
    private void requireStudent(int studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("A valid student account is required.");
        }
    }
}
