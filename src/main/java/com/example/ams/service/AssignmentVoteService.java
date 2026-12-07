package com.example.ams.service;

import com.example.ams.dao.AssignmentVoteDAO;
import com.example.ams.dao.AssignmentVoteDAO.ClassRow;
import com.example.ams.dao.AssignmentVoteDAO.Option;
import com.example.ams.dao.AssignmentVoteDAO.VoteRow;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Nghiệp vụ UC19 Assignment Vote: sinh viên vote đề tài, giáo viên cấu hình và xem kết quả. */
public class AssignmentVoteService {

    private final AssignmentVoteDAO dao = new AssignmentVoteDAO();

    public record Result(boolean ok, String message) {
        static Result ok(String m) { return new Result(true, m); }
        static Result fail(String m) { return new Result(false, m); }
    }

    /** Dữ liệu màn Vote của sinh viên. blockedMessage != null nghĩa là không được vào lớp này. */
    public record StudentPage(ClassRow classRow, List<Option> options, Integer votedAssignmentId,
                              boolean open, String blockedMessage) {
        public ClassRow getClassRow() { return classRow; }
        public List<Option> getOptions() { return options; }
        public Integer getVotedAssignmentId() { return votedAssignmentId; }
        public boolean isOpen() { return open; }
        public String getBlockedMessage() { return blockedMessage; }
    }

    /** Dữ liệu màn quản lý vote của giáo viên. */
    public record TeacherPage(ClassRow classRow, List<Option> options, List<VoteRow> votes,
                              LocalDateTime deadline, String blockedMessage) {
        public ClassRow getClassRow() { return classRow; }
        public List<Option> getOptions() { return options; }
        public List<VoteRow> getVotes() { return votes; }
        public LocalDateTime getDeadline() { return deadline; }
        public String getBlockedMessage() { return blockedMessage; }
    }

    private static boolean isActive(String s) {
        return "ACTIVE".equalsIgnoreCase(s) || "ENROLLED".equalsIgnoreCase(s);
    }

    private static String enrollmentMessage(String s) {
        if (s == null) return "Bạn không thuộc lớp này.";
        if ("PENDING".equalsIgnoreCase(s)) return "Bạn đang chờ duyệt vào lớp, chưa thể vote.";
        if ("DROPPED".equalsIgnoreCase(s)) return "Bạn đã rời lớp này (DROPPED), không thể vote.";
        if ("COMPLETED".equalsIgnoreCase(s)) return "Lớp đã kết thúc (COMPLETED), chỉ xem, không thể vote.";
        return "Bạn không có quyền vote trong lớp này.";
    }

    private static boolean isOpen(Option o) {
        return o.voteEnabled() && (o.voteDeadline() == null || o.voteDeadline().isAfter(LocalDateTime.now()));
    }

    // ---------------- Sinh viên ----------------

    public StudentPage loadStudentPage(int classId, int studentId) throws SQLException {
        ClassRow cls = dao.findClass(classId);
        if (cls == null) return new StudentPage(null, List.of(), null, false, "Không tìm thấy lớp.");
        String enr = dao.findEnrollmentStatus(classId, studentId);
        boolean active = isActive(enr);
        // COMPLETED vẫn được xem lại kết quả vote của mình, nhưng không đổi được.
        if (!active && !"COMPLETED".equalsIgnoreCase(enr)) {
            return new StudentPage(cls, List.of(), null, false, enrollmentMessage(enr));
        }
        List<Option> options = dao.findOptions(classId, true);
        Integer voted = dao.findVotedAssignment(classId, studentId);
        boolean open = active && options.stream().anyMatch(AssignmentVoteService::isOpen);
        return new StudentPage(cls, options, voted, open, null);
    }

    public Result vote(int classId, int assignmentId, int studentId) throws SQLException {
        String enr = dao.findEnrollmentStatus(classId, studentId);
        if (!isActive(enr)) return Result.fail(enrollmentMessage(enr));
        Option chosen = null;
        for (Option o : dao.findOptions(classId, true)) {
            if (o.assignmentId() == assignmentId) chosen = o;
        }
        if (chosen == null) return Result.fail("Đề tài này không có trong danh sách vote của lớp.");
        if (!isOpen(chosen)) return Result.fail("Đã hết hạn vote, bạn không thể chọn hoặc đổi nữa.");
        Integer previous = dao.findVotedAssignment(classId, studentId);
        dao.upsertVote(classId, assignmentId, studentId);
        return Result.ok(previous == null
                ? "Đã ghi nhận vote cho \"" + chosen.title() + "\"."
                : "Đã đổi vote sang \"" + chosen.title() + "\".");
    }

    // ---------------- Giáo viên ----------------

    public List<ClassRow> listTeacherClasses(int teacherId) throws SQLException {
        return dao.findClassesByTeacher(teacherId);
    }

    private boolean canManage(int userId, String role, int classId) throws SQLException {
        return "ADMIN".equalsIgnoreCase(role) || dao.isTeacherOfClass(userId, classId);
    }

    public TeacherPage loadTeacherPage(int classId, int userId, String role) throws SQLException {
        ClassRow cls = dao.findClass(classId);
        if (cls == null) return new TeacherPage(null, List.of(), List.of(), null, "Không tìm thấy lớp.");
        if (!canManage(userId, role, classId)) {
            return new TeacherPage(cls, List.of(), List.of(), null, "Bạn không phụ trách lớp này.");
        }
        List<Option> options = dao.findOptions(classId, false);
        LocalDateTime deadline = options.stream().filter(Option::voteEnabled)
                .map(Option::voteDeadline).filter(d -> d != null).findFirst().orElse(null);
        return new TeacherPage(cls, options, dao.findVotes(classId), deadline, null);
    }

    public Result saveSettings(int classId, int userId, String role, List<Integer> enabledIds, LocalDateTime deadline)
            throws SQLException {
        if (dao.findClass(classId) == null) return Result.fail("Không tìm thấy lớp.");
        if (!canManage(userId, role, classId)) return Result.fail("Bạn không phụ trách lớp này.");
        if (!enabledIds.isEmpty()) {
            if (deadline == null) return Result.fail("Vui lòng chọn hạn vote.");
            if (!deadline.isAfter(LocalDateTime.now())) return Result.fail("Hạn vote phải ở tương lai.");
        }
        dao.saveSettings(classId, new ArrayList<>(enabledIds), enabledIds.isEmpty() ? null : deadline);
        return Result.ok(enabledIds.isEmpty() ? "Đã tắt vote cho lớp." : "Đã lưu cấu hình vote (" + enabledIds.size() + " đề tài).");
    }
}
