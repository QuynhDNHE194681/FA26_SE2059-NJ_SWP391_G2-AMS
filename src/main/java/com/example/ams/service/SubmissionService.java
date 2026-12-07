package com.example.ams.service;

import com.example.ams.dao.AssignmentDAO;
import com.example.ams.dao.GroupDAO;
import com.example.ams.dao.SubmissionFlowDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dto.SubmissionRowDTO;
import com.example.ams.entity.Assignment;
import com.example.ams.entity.Evaluation;
import com.example.ams.entity.Group;
import com.example.ams.entity.Submission;
import com.example.ams.entity.User;
import com.example.ams.util.SubmissionFileStorage;
import com.example.ams.util.SubmissionRules;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Business operations for student submissions and teacher submission detail. */
public class SubmissionService {

    private final SubmissionFlowDAO flowDAO;
    private final AssignmentDAO assignmentDAO;
    private final UserDAO userDAO;
    private final GroupDAO groupDAO;

    public SubmissionService() {
        this(new SubmissionFlowDAO(), new AssignmentDAO(), new UserDAO(), new GroupDAO());
    }

    SubmissionService(SubmissionFlowDAO flowDAO, AssignmentDAO assignmentDAO, UserDAO userDAO, GroupDAO groupDAO) {
        this.flowDAO = flowDAO;
        this.assignmentDAO = assignmentDAO;
        this.userDAO = userDAO;
        this.groupDAO = groupDAO;
    }

    public SubmissionPageData loadSubmissionPage(int assignmentId, int studentId, String linkValue)
            throws SQLException {
        Integer classId = flowDAO.findAssignmentClassId(assignmentId);
        if (classId == null) {
            return null;
        }
        String enrollment = flowDAO.findEnrollmentStatus(classId, studentId);
        if (!SubmissionRules.canViewClass(enrollment)) {
            return new SubmissionPageData(null, List.of(), null, null, null, null, false, false,
                    null, "", "", linkValue, SubmissionRules.classAccessMessage(enrollment));
        }

        Assignment assignment = flowDAO.findAccessibleAssignment(assignmentId, studentId);
        if (assignment == null) {
            return null;
        }
        LocalDateTime now = LocalDateTime.now();
        List<Submission> history = flowDAO.findHistory(assignmentId, studentId);
        Submission latest = history.isEmpty() ? null : history.get(0);
        String latestStatus = latest == null ? null : latest.getStatus();
        Evaluation evaluation = latest == null ? null : flowDAO.findLatestEvaluation(latest.getSubmissionId());
        Integer targetGroupId = flowDAO.findTargetGroupId(assignmentId, studentId);
        Group group = targetGroupId == null ? null : groupDAO.findById(targetGroupId);
        String blockedReason = SubmissionRules.isReadOnlyEnrollment(enrollment)
                ? SubmissionRules.READ_ONLY_CLASS_MESSAGE
                : SubmissionRules.submitBlockedReason(assignment.getStatus(), assignment.getStartDate(),
                        latestStatus, now);

        return new SubmissionPageData(assignment, history, latest, evaluation,
                group == null ? null : group.getGroupName(),
                SubmissionRules.displayStatus(assignment.getStatus(), assignment.getStartDate(),
                        assignment.getDueDate(), latestStatus, now),
                blockedReason == null, assignment.getDueDate() != null && now.isAfter(assignment.getDueDate()),
                blockedReason, latest == null ? "" : SubmissionFileStorage.displayName(latest.getFileUrl()),
                latest == null ? "" : SubmissionRules.lateBy(assignment.getDueDate(), latest.getSubmittedAt()),
                linkValue, null);
    }

    public SubmitResult submit(int assignmentId, int studentId, String link, InputStream file, long fileSize,
                               String originalFileName) throws SQLException, IOException {
        Integer classId = flowDAO.findAssignmentClassId(assignmentId);
        if (classId == null) {
            return new SubmitResult(SubmitStatus.NOT_FOUND, null, null);
        }
        String enrollment = flowDAO.findEnrollmentStatus(classId, studentId);
        if (!SubmissionRules.canViewClass(enrollment)) {
            return new SubmitResult(SubmitStatus.ACCESS_BLOCKED,
                    SubmissionRules.classAccessMessage(enrollment), null);
        }

        Assignment assignment = flowDAO.findAccessibleAssignment(assignmentId, studentId);
        if (assignment == null) {
            return new SubmitResult(SubmitStatus.NOT_FOUND, null, null);
        }
        LocalDateTime now = LocalDateTime.now();
        List<Submission> history = flowDAO.findHistory(assignmentId, studentId);
        String latestStatus = history.isEmpty() ? null : history.get(0).getStatus();
        String blockedReason = SubmissionRules.isReadOnlyEnrollment(enrollment)
                ? SubmissionRules.READ_ONLY_CLASS_MESSAGE
                : SubmissionRules.submitBlockedReason(assignment.getStatus(), assignment.getStartDate(),
                        latestStatus, now);
        if (blockedReason != null) {
            return new SubmitResult(SubmitStatus.VALIDATION_ERROR, blockedReason, null);
        }

        String linkError = SubmissionRules.validateLink(link);
        if (linkError != null) {
            return new SubmitResult(SubmitStatus.VALIDATION_ERROR, linkError, null);
        }
        String cleanLink = link == null || link.isBlank() ? null : link.trim();
        boolean hasFile = file != null && fileSize > 0 && originalFileName != null && !originalFileName.isBlank();
        if (!hasFile && cleanLink == null) {
            return new SubmitResult(SubmitStatus.VALIDATION_ERROR,
                    "Vui lòng tải lên file .zip/.pdf hoặc dán link bài nộp.", null);
        }

        Integer targetGroupId = flowDAO.findTargetGroupId(assignmentId, studentId);
        String fileUrl = null;
        if (hasFile) {
            try {
                fileUrl = SubmissionFileStorage.save(file, fileSize, originalFileName, assignmentId, studentId);
            } catch (IllegalArgumentException e) {
                return new SubmitResult(SubmitStatus.VALIDATION_ERROR, e.getMessage(), null);
            }
        }

        String status = SubmissionRules.statusForNewSubmission(assignment.getDueDate(), now);
        int submissionId;
        try {
            submissionId = flowDAO.insertIfNotEvaluated(assignmentId, studentId, targetGroupId,
                    fileUrl, cleanLink, status, Timestamp.valueOf(now));
        } catch (Exception e) {
            if (fileUrl != null) {
                SubmissionFileStorage.deleteQuietly(fileUrl);
            }
            throw e;
        }
        if (submissionId < 0) {
            if (fileUrl != null) {
                SubmissionFileStorage.deleteQuietly(fileUrl);
            }
            return new SubmitResult(SubmitStatus.VALIDATION_ERROR,
                    "Bài nộp của bạn đã được chấm điểm nên không thể nộp lại.", null);
        }
        if (submissionId == 0) {
            if (fileUrl != null) {
                SubmissionFileStorage.deleteQuietly(fileUrl);
            }
            return new SubmitResult(SubmitStatus.NOT_FOUND, null, null);
        }
        return new SubmitResult(SubmitStatus.SUBMITTED, null, status);
    }

    public StudentDownloadResult findStudentDownload(int submissionId, int studentId) throws SQLException {
        Submission submission = flowDAO.findSubmissionById(submissionId);
        if (submission == null || submission.getAssignmentId() == null) {
            return new StudentDownloadResult(null, null);
        }
        Integer classId = flowDAO.findAssignmentClassId(submission.getAssignmentId());
        String enrollment = classId == null ? null : flowDAO.findEnrollmentStatus(classId, studentId);
        if (!SubmissionRules.canViewClass(enrollment)) {
            return new StudentDownloadResult(null, SubmissionRules.classAccessMessage(enrollment));
        }
        if (submission.getFileUrl() == null || "DRAFT".equalsIgnoreCase(submission.getStatus())
                || !flowDAO.canStudentDownloadSubmission(submission.getSubmissionId(), studentId)) {
            return new StudentDownloadResult(null, null);
        }
        return new StudentDownloadResult(submission, null);
    }

    public TeacherSubmissionData loadTeacherSubmissionDetail(int submissionId, int userId, String role)
            throws SQLException {
        Submission submission = flowDAO.findSubmissionById(submissionId);
        if (submission == null || "DRAFT".equalsIgnoreCase(submission.getStatus())) {
            return null;
        }
        Assignment assignment = submission.getAssignmentId() == null
                ? null : assignmentDAO.findById(submission.getAssignmentId());
        if (assignment == null) {
            return null;
        }
        if (!"ADMIN".equalsIgnoreCase(role) && !Objects.equals(assignment.getTeacherId(), userId)) {
            throw new SecurityException("Access denied");
        }

        Integer submitterId = submission.getGroupId() != null
                ? submission.getSubmitterId() : submission.getStudentId();
        if (submitterId == null) {
            throw new IllegalStateException("Submission has no submitter");
        }
        User submitter = userDAO.findById(submitterId);
        Group group = submission.getGroupId() == null ? null : groupDAO.findById(submission.getGroupId());
        List<SubmissionRowDTO> history = submission.getGroupId() == null
                ? flowDAO.findHistoryRows(submission.getAssignmentId(), submitterId)
                : flowDAO.findGroupHistoryRows(submission.getAssignmentId(), submission.getGroupId());
        int latestId = history.isEmpty() ? submission.getSubmissionId() : history.get(0).getSubmissionId();
        Evaluation evaluation = flowDAO.findLatestEvaluation(submission.getSubmissionId());
        return new TeacherSubmissionData(submission, assignment, submitter, group, history, latestId,
                Objects.equals(latestId, submission.getSubmissionId()), evaluation,
                SubmissionRules.lateBy(assignment.getDueDate(), submission.getSubmittedAt()),
                SubmissionFileStorage.displayName(submission.getFileUrl()),
                SubmissionFileStorage.exists(submission.getFileUrl()),
                SubmissionFileStorage.isPdf(submission.getFileUrl()));
    }

    public enum SubmitStatus {
        SUBMITTED,
        VALIDATION_ERROR,
        ACCESS_BLOCKED,
        NOT_FOUND
    }

    public record SubmitResult(SubmitStatus status, String message, String submissionStatus) {}

    public record StudentDownloadResult(Submission submission, String accessDeniedMessage) {}

    public record SubmissionPageData(Assignment assignment, List<Submission> history, Submission latest,
                                     Evaluation evaluation, String submissionGroupName, String displayStatus,
                                     boolean canSubmit, boolean overdue, String blockedReason, String latestFileName,
                                     String lateBy, String linkValue, String accessDeniedMessage) {}

    public record TeacherSubmissionData(Submission submission, Assignment assignment, User submitter, Group group,
                                        List<SubmissionRowDTO> history, int latestId, boolean latest,
                                        Evaluation evaluation, String lateBy, String fileName, boolean fileExists,
                                        boolean filePdf) {}
}
