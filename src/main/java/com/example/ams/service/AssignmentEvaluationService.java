package com.example.ams.service;

import com.example.ams.dao.*;
import com.example.ams.dto.*;
import com.example.ams.entity.*;
import com.example.ams.util.RubricUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class AssignmentEvaluationService {

    private final SubmissionDAO submissionDAO = new SubmissionDAO();
    private final EvaluationDAO evaluationDAO = new EvaluationDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final AssignmentTemplateDAO templateDAO = new AssignmentTemplateDAO();
    private final AssignmentScopeDAO assignmentScopeDAO = new AssignmentScopeDAO();
    private final ClassDAO classDAO = new ClassDAO();
    private final GroupDAO groupDAO = new GroupDAO();

    public List<Submission> listSubmissions(int assignmentId) throws SQLException {
        return submissionDAO.findByAssignment(assignmentId);
    }

    public List<SubmissionRowDTO> listSubmissionRows(int assignmentId, String search, String status)
            throws SQLException {
        return submissionDAO.findRowsByAssignment(assignmentId, search, status);
    }

    public Submission getSubmission(int id) throws SQLException {
        return submissionDAO.findById(id);
    }

    public List<RubricCriterionDTO> getRubricCriteria(int assignmentId) throws SQLException {
        return RubricUtil.parse(templateDAO.findRubricByAssignment(assignmentId));
    }

    public Evaluation evaluate(EvaluationRequestDTO req, int teacherId) throws SQLException {
        Submission s = submissionDAO.findById(req.submissionId());
        if (s == null)
            throw new IllegalArgumentException("Submission not found");

        Assignment a = assignmentDAO.findById(s.getAssignmentId());
        if (a == null)
            throw new IllegalArgumentException("Assignment not found");

        List<RubricCriterionDTO> criteria = getRubricCriteria(a.getAssignmentId());
        double total = 0;
        Map<String, Double> scores = req.criteriaScores() == null ? Map.of() : req.criteriaScores();
        Map<String, String> comments = req.criteriaComments() == null ? Map.of() : req.criteriaComments();
        List<CriterionScoreDTO> detailList = new ArrayList<>();

        for (RubricCriterionDTO c : criteria) {
            Double score = scores.get(c.criterionId());
            if (score == null)
                throw new IllegalArgumentException("Missing score for " + c.criterionName());
            if (score < 0 || score > c.maxPoints())
                throw new IllegalArgumentException("Score out of range for " + c.criterionName());
            total += score;

            String comment = comments.get(c.criterionId());
            detailList.add(new CriterionScoreDTO(c.criterionId(), c.criterionName(), c.maxPoints(), score, comment));
        }

        double max = RubricUtil.max(criteria);
        String result = total >= passThreshold(max) ? "PASSED" : "FAILED";

        Evaluation e = new Evaluation();
        e.setSubmissionId(s.getSubmissionId());
        e.setTeacherId(teacherId);
        e.setScore(BigDecimal.valueOf(Math.round(total * 100.0) / 100.0));
        e.setFeedback(req.feedback());
        e.setResult(result);
        e.setCriteriaScores(RubricUtil.toJson(detailList));
        e.setCriteriaList(detailList);
        e.setEvaluatedAt(LocalDateTime.now());
        evaluationDAO.save(e);
        return evaluationDAO.findBySubmission(s.getSubmissionId());
    }

    private double passThreshold(double max) {
        return max * 0.5;
    }

    // ==========================================
    // bo sung quan ly Assignment (NTK)
    // ==========================================
    public List<Assignment> listAssignmentsByTeacher(int teacherId, String search, String status) throws SQLException {
        return listAssignmentsByTeacher(teacherId, search, status, null);
    }

    public List<Assignment> listAssignmentsByTeacher(int teacherId, String search, String status, Integer classId)
            throws SQLException {
        return assignmentDAO.findByTeacher(teacherId, search, status, classId);
    }

    public List<Assignment> listAssignmentsByTeacher(int teacherId, String search, String status, Integer classId,
                                                     Integer templateId) throws SQLException {
        return assignmentDAO.findByTeacher(teacherId, search, status, classId, templateId);
    }

    public Assignment getAssignmentById(int assignmentId) throws SQLException {
        // assignments.class_id is the canonical class for the assignment form;
        // assignment_scopes stores how that assignment is targeted (class/group).
        return assignmentDAO.findById(assignmentId);
    }

    public List<AssignmentTemplate> listTemplatesForClass(int classId, int teacherId) throws SQLException {
        return templateDAO.findAvailableForClass(classId, teacherId);
    }

    public List<AssignmentTemplate> listTemplatesForTeacher(int teacherId) throws SQLException {
        return templateDAO.findAvailableForTeacher(teacherId);
    }

    public List<AssignmentScope> getAssignmentScopes(int assignmentId) throws SQLException {
        return assignmentScopeDAO.findByAssignmentId(assignmentId);
    }

    public List<Group> listActiveGroupsForClass(int classId) throws SQLException {
        return groupDAO.findByClass(classId).stream()
                .filter(group -> "ACTIVE".equalsIgnoreCase(group.getStatus()))
                .toList();

    }

    public void saveOrUpdateAssignment(AssignmentFormDTO dto) throws SQLException {
        if (dto.getStartDate() == null || dto.getDueDate() == null) {
            throw new IllegalArgumentException("Vui lòng nhập thời điểm bắt đầu và hạn nộp Assignment.");
        }
        if (dto.getAssignmentId() == null && dto.getStartDate() != null
                && dto.getStartDate().isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new IllegalArgumentException("Ngày bắt đầu của Assignment mới không được ở trong quá khứ.");
        }
        if (dto.getDueDate() != null && dto.getStartDate() != null && !dto.getDueDate().isAfter(dto.getStartDate())) {
            throw new IllegalArgumentException("Hạn nộp (Due Date) phải sau Thời điểm bắt đầu (Start Date).");
        }
        if (dto.getTitle() == null || dto.getTitle().trim().length() < 3 || dto.getTitle().trim().length() > 200) {
            throw new IllegalArgumentException("Tiêu đề bài tập phải từ 3 đến 200 ký tự.");
        }
        if (!Set.of("DRAFT", "PUBLISHED").contains(
                dto.getStatus() == null ? "" : dto.getStatus().trim().toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Chọn lưu nháp hoặc xuất bản Assignment.");
        }

        if (dto.getTargetClassId() == null || classDAO.findById(dto.getTargetClassId()) == null
                || !classDAO.isTeacherAssignedToClass(dto.getTargetClassId(), dto.getTeacherId())) {
            throw new IllegalArgumentException("Chọn một lớp mà bạn được phân công giảng dạy.");
        }
        String scopeType = dto.getScopeType() == null ? "" : dto.getScopeType().trim().toUpperCase(Locale.ROOT);
        if (!"GROUP".equals(scopeType) && !"INDIVIDUAL".equals(scopeType)) {
            throw new IllegalArgumentException("Loại bài phải là GROUP hoặc INDIVIDUAL.");
        }
        if (!templateDAO.isAvailableForClass(dto.getTemplateId(), dto.getTargetClassId(), dto.getTeacherId())) {
            throw new IllegalArgumentException("Template không thuộc môn học được phân công cho lớp này.");
        }
        if ("GROUP".equals(scopeType)) {
            if (dto.getTargetGroupId() != null && dto.getTargetGroupId() > 0) {
                Group g = groupDAO.findById(dto.getTargetGroupId());
                if (g == null || g.getClassId() == null || !g.getClassId().equals(dto.getTargetClassId())) {
                    throw new IllegalArgumentException("Nhóm này không thuộc lớp đã chọn.");
                }
                if (!"ACTIVE".equalsIgnoreCase(g.getStatus())) {
                    throw new IllegalArgumentException("Chỉ có thể giao bài cho nhóm đang hoạt động.");
                }
                if (g.getMemberCount() == 0) {
                    throw new IllegalArgumentException("Không thể giao bài cho nhóm chưa có thành viên.");
                }
            }
        }

        Assignment existing = dto.getAssignmentId() == null ? null : assignmentDAO.findById(dto.getAssignmentId());
        if (dto.getAssignmentId() != null
                && (existing == null || !Objects.equals(existing.getTeacherId(), dto.getTeacherId()))) {
            throw new IllegalArgumentException("Không tìm thấy Assignment hoặc bạn không có quyền sửa.");
        }
        // Closed/Completed assignments must never be edited, even if dates are valid.
        if (existing != null && ("CLOSED".equalsIgnoreCase(existing.getStatus())
                || "COMPLETED".equalsIgnoreCase(existing.getStatus()))) {
            throw new IllegalArgumentException("Bài tập đã đóng và không thể chỉnh sửa.");
        }
        if (existing != null && existing.getStartDate() != null
                && !LocalDateTime.now().isBefore(existing.getStartDate())) {
            if (!Objects.equals(existing.getClassId(), dto.getTargetClassId())
                    || !Objects.equals(existing.getTemplateId(), dto.getTemplateId())
                    || !Objects.equals(existing.getStartDate(), dto.getStartDate())
                    || !Objects.equals(existing.getTitle(), dto.getTitle().trim())) {
                throw new IllegalArgumentException(
                        "Assignment đã bắt đầu: không được đổi lớp, template, tiêu đề hoặc ngày bắt đầu.");
            }
            if (dto.getDueDate().isBefore(existing.getDueDate())) {
                throw new IllegalArgumentException("Không được rút ngắn hạn nộp của Assignment đã bắt đầu.");
            }
        }

    List<AssignmentScope> existingScopes = existing == null
            ? List.of()
            : assignmentScopeDAO.findByAssignmentId(existing.getAssignmentId());
    boolean replaceScopes = existing != null
            && (!Objects.equals(existing.getClassId(), dto.getTargetClassId())
            || !matchesScope(existingScopes, scopeType, dto.getTargetGroupId()));
        if (replaceScopes && existing.getStartDate() != null
            && !LocalDateTime.now().isBefore(existing.getStartDate())) {
        throw new IllegalArgumentException("Assignment đã bắt đầu: không thể thay đổi loại bài hoặc nhóm nhận bài.");
    }

    Assignment a = new Assignment();
        if (dto.getAssignmentId() != null) {
        a.setAssignmentId(dto.getAssignmentId());
    }
        a.setClassId(dto.getTargetClassId());
        a.setTemplateId(dto.getTemplateId());
        a.setClassId(dto.getTargetClassId());
        a.setTeacherId(dto.getTeacherId());
        a.setTitle(dto.getTitle().trim());
        a.setDescription(dto.getDescription());
        a.setStartDate(dto.getStartDate());
        a.setDueDate(dto.getDueDate());
        a.setStatus(dto.getStatus());

    // Mở connection chung để quản lý Transaction
        try (Connection conn = assignmentDAO.getConnection()) {
        conn.setAutoCommit(false); // Bắt đầu Transaction
        try {
            // HuyLQ update: Khoa assignment truoc de thao tac sua va dong dung cung thu tu khoa
            int assignmentId = assignmentDAO.saveOrUpdate(a, conn);
            if (assignmentId <= 0) {
                throw new IllegalArgumentException("Không thể lưu. Bài tập có thể đã được đóng hoặc không còn khả dụng.");
            }

            if (replaceScopes && (assignmentDAO.hasSubmissions(dto.getAssignmentId(), conn)
                    || assignmentDAO.hasTasks(dto.getAssignmentId(), conn))) {
                throw new IllegalArgumentException(
                        "Không thể đổi lớp hoặc đối tượng nhận bài sau khi đã có bài nộp hoặc task.");
            }
            if (replaceScopes) {
                assignmentScopeDAO.deleteByAssignmentId(dto.getAssignmentId(), conn);
            }

            if ("GROUP".equals(scopeType)) {
                if (dto.getTargetGroupId() != null && dto.getTargetGroupId() > 0) {
                    boolean hasMatchingGroupScope = existingScopes.stream()
                            .anyMatch(scope -> "GROUP".equalsIgnoreCase(scope.getScopeType())
                                    && Objects.equals(scope.getGroupId(), dto.getTargetGroupId()));
                    if (replaceScopes || !hasMatchingGroupScope) {
                        AssignmentScope scope = new AssignmentScope();
                        scope.setAssignmentId(assignmentId);
                        scope.setGroupId(dto.getTargetGroupId());
                        scope.setScopeType("GROUP");
                        scope.setStatus("ACTIVE");
                        assignmentScopeDAO.insertScope(scope, conn);
                    }
                }
            } else {
                assignmentScopeDAO.insertIndividualScopes(assignmentId, dto.getTargetClassId(), conn);
            }

            conn.commit(); // Thành công cả 2 mới ghi vào DB
        } catch (Exception e) {
            conn.rollback(); // Lỗi bất kỳ ở bước nào (ví dụ sai Class ID) -> Hủy sạch cả 2
            throw e;
        }
    }
}

/** HuyLQ update: Dong assignment va cac scope trong cung giao dich */
public void closeAssignment(int assignmentId, int teacherId) throws SQLException {
    if (assignmentId <= 0 || teacherId <= 0) {
        throw new IllegalArgumentException("Bài tập hoặc giảng viên không hợp lệ.");
    }
    try (Connection connection = assignmentDAO.getConnection()) {
        connection.setAutoCommit(false);
        try {
            if (!assignmentDAO.closePublishedAssignment(assignmentId, teacherId, connection)) {
                throw new IllegalArgumentException("Chỉ có thể đóng bài tập đang mở do bạn phụ trách.");
            }
            assignmentScopeDAO.closeScopesForAssignment(assignmentId, connection);
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        }
    }
}

private boolean matchesScope(List<AssignmentScope> scopes, String scopeType, Integer groupId) {
    if (scopes.isEmpty()) {
        return "INDIVIDUAL".equals(scopeType);
    }
    if ("GROUP".equals(scopeType)) {
        return scopes.size() == 1
                && "GROUP".equalsIgnoreCase(scopes.get(0).getScopeType())
                && Objects.equals(scopes.get(0).getGroupId(), groupId);
    }
    return scopes.stream().allMatch(scope -> "INDIVIDUAL".equalsIgnoreCase(scope.getScopeType()));
}

public void deleteAssignment(int assignmentId, int teacherId) throws SQLException {
    // Mở connection để đảm bảo xóa cả scope lẫn assignment trong transaction (hoặc
    // xóa scope trước rồi xóa assignment)
    try (Connection conn = assignmentDAO.getConnection()) {
        conn.setAutoCommit(false);
        try {
            if (assignmentDAO.hasSubmissions(assignmentId, conn)) {
                throw new IllegalArgumentException("Không thể xóa bài tập đã có bài nộp");
            }
            if (assignmentDAO.hasTimeLogs(assignmentId, conn)) {
                throw new IllegalArgumentException(
                        "Không thể xóa bài tập vì các nhiệm vụ của bài tập đã có time log");
            }

            assignmentScopeDAO.deleteByAssignmentId(assignmentId, conn);
            int deleted = assignmentDAO.deleteById(assignmentId, teacherId, conn);
            if (deleted == 0) {
                throw new IllegalArgumentException("Không tìm thấy bài tập");
            }

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        }
    }
}
}
