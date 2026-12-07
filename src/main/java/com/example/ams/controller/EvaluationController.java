package com.example.ams.controller;

import com.example.ams.dto.*;
import com.example.ams.service.AssignmentEvaluationService;
import com.example.ams.service.SubmissionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import com.example.ams.dao.AssignmentDAO;
import com.example.ams.dao.SubmissionFlowDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.entity.*;
import com.example.ams.util.SubmissionFileStorage;

@WebServlet(urlPatterns = {
        "/evaluations",
        "/teacher/submissions",
        "/teacher/submission/detail",
        "/teacher/submission/file",
        "/student/submission",
        "/student/submission/file"
})
/** Hiển thị bài nộp và tiếp nhận điểm cùng nhận xét đánh giá của giảng viên. */
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 25L * 1024 * 1024,
        maxRequestSize = 26L * 1024 * 1024)
public class EvaluationController extends HttpServlet {

    private static final String TOKEN_ATTR = "submissionFormToken";

    private final AssignmentEvaluationService service = new AssignmentEvaluationService();
    private final SubmissionFlowDAO flowDAO = new SubmissionFlowDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final SubmissionService submissionService = new SubmissionService();

    /**
     * Điều hướng theo đường dẫn: màn sinh viên, danh sách và chi tiết bài nộp, hoặc biểu mẫu chấm điểm.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/student/submission" -> studentSubmissionPage(req, resp);
            case "/student/submission/file" -> studentDownloadFile(req, resp);
            case "/teacher/submissions" -> submissionList(req, resp);
            case "/teacher/submission/detail", "/teacher/submission/file" -> teacherSubmissionDetail(req, resp, path);
            default -> evaluationsGet(req, resp);
        }
    }

    /**
     * Nhận bài nộp của sinh viên hoặc điểm và nhận xét của giảng viên.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/student/submission".equals(req.getServletPath())) {
            studentSubmit(req, resp);
        } else {
            evaluationsPost(req, resp);
        }
    }

    // ===================================================================================
    // Assignment Submission (UC15, UC16)
    // ===================================================================================

    private void studentSubmissionPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            Integer assignmentId = parseId(req.getParameter("assignmentId"));
            if (assignmentId == null) {
                resp.sendRedirect(req.getContextPath() + "/classes");
                return;
            }
            renderSubmissionPage(req, resp, user, assignmentId, null, null);
        } catch (Exception e) {
            log("Failed to load submission page", e);
            req.setAttribute("error", "Không thể tải màn hình nộp bài. Vui lòng thử lại.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    private void studentSubmit(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        Integer assignmentId = parseId(req.getParameter("assignmentId"));
        if (assignmentId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "assignmentId không hợp lệ");
            return;
        }
        String link = null;
        try {
            link = req.getParameter("submissionLink");
            HttpSession session = req.getSession();
            Object expected = session.getAttribute(TOKEN_ATTR + assignmentId);
            session.removeAttribute(TOKEN_ATTR + assignmentId);
            String given = req.getParameter("formToken");
            if (expected == null || given == null || !expected.equals(given)) {
                renderSubmissionPage(req, resp, user, assignmentId,
                        "Biểu mẫu đã được gửi hoặc đã hết hạn. Vui lòng kiểm tra trạng thái bài nộp bên dưới rồi thử lại nếu cần.",
                        link);
                return;
            }

            Part part = req.getPart("file");
            boolean hasFile = part != null && part.getSize() > 0
                    && part.getSubmittedFileName() != null && !part.getSubmittedFileName().isBlank();
            SubmissionService.SubmitResult result;
            if (hasFile) {
                try (InputStream input = part.getInputStream()) {
                    result = submissionService.submit(assignmentId, user.getId(), link, input,
                            part.getSize(), part.getSubmittedFileName());
                }
            } else {
                result = submissionService.submit(assignmentId, user.getId(), link, null, 0, null);
            }
            if (result.status() == SubmissionService.SubmitStatus.NOT_FOUND) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài tập");
                return;
            }
            if (result.status() == SubmissionService.SubmitStatus.ACCESS_BLOCKED) {
                session.setAttribute("flashError", result.message());
                resp.sendRedirect(req.getContextPath() + "/classes");
                return;
            }
            if (result.status() == SubmissionService.SubmitStatus.VALIDATION_ERROR) {
                renderSubmissionPage(req, resp, user, assignmentId, result.message(), link);
                return;
            }

            session.setAttribute("flashSuccess", "SUBMITTED_LATE".equals(result.submissionStatus())
                    ? "Nộp bài thành công (nộp muộn so với hạn)."
                    : "Nộp bài thành công.");
            resp.sendRedirect(req.getContextPath() + "/student/submission?assignmentId=" + assignmentId);
        } catch (IllegalStateException e) {
            try {
                renderSubmissionPage(req, resp, user, assignmentId,
                        "File nộp vượt quá dung lượng tối đa 25MB (tổng yêu cầu tối đa 26MB).", link);
            } catch (Exception ex) {
                resp.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            }
        } catch (Exception e) {
            log("Failed to submit assignment", e);
            req.setAttribute("error", "Không thể nộp bài lúc này. Vui lòng thử lại.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    /**
     * Nạp dữ liệu và forward sang assignment-submission.jsp; trả 404 nếu sinh viên không có quyền với bài tập.
     */
    private void renderSubmissionPage(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO user,
                                      int assignmentId, String error, String linkValue)
            throws ServletException, IOException {
        try {
            SubmissionService.SubmissionPageData page =
                    submissionService.loadSubmissionPage(assignmentId, user.getId(), linkValue);
            if (page == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài tập");
                return;
            }
            if (page.accessDeniedMessage() != null) {
                req.getSession().setAttribute("flashError", page.accessDeniedMessage());
                resp.sendRedirect(req.getContextPath() + "/classes");
                return;
            }

            String token = UUID.randomUUID().toString();
            req.getSession().setAttribute(TOKEN_ATTR + assignmentId, token);
            moveFlash(req);
            req.setAttribute("assignment", page.assignment());
            req.setAttribute("submissionGroupName", page.submissionGroupName());
            req.setAttribute("latest", page.latest());
            req.setAttribute("history", page.history());
            req.setAttribute("evaluation", page.evaluation());
            req.setAttribute("displayStatus", page.displayStatus());
            req.setAttribute("overdue", page.overdue());
            req.setAttribute("blockedReason", page.blockedReason());
            req.setAttribute("canSubmit", page.canSubmit());
            req.setAttribute("latestFileName", page.latestFileName());
            req.setAttribute("lateBy", page.lateBy());
            req.setAttribute("formToken", token);
            req.setAttribute("linkValue", page.linkValue());
            if (error != null) {
                req.setAttribute("error", error);
            }
            // HuyLQ update: Hien thi scope va task doc lap cua assignment da duoc kiem tra quyen
            req.setAttribute("assignmentScopes", new com.example.ams.dao.StudentScopeDAO().findVisibleByStudent(user.getId()).stream()
                    .filter(scope -> scope.getAssignmentId() == assignmentId).toList());
            req.setAttribute("assignmentTasks", com.example.ams.service.TaskService.INSTANCE.getTasksByStudent(user.getId(), assignmentId, "ALL", null));
            req.getRequestDispatcher("/WEB-INF/views/student/assignment-submission.jsp").forward(req, resp);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    /**
     * Sinh viên chỉ tải lại được file của chính mình.
     */
    private void studentDownloadFile(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            Integer id = parseId(req.getParameter("id"));
            SubmissionService.StudentDownloadResult result = id == null ? null
                    : submissionService.findStudentDownload(id, user.getId());
            if (result != null && result.accessDeniedMessage() != null) {
                req.getSession().setAttribute("flashError", result.accessDeniedMessage());
                resp.sendRedirect(req.getContextPath() + "/classes");
                return;
            }
            Submission s = result == null ? null : result.submission();
            if (s == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            SubmissionFileStorage.serve(resp, s.getFileUrl(), false);
        } catch (Exception e) {
            log("Failed to download student file", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    // ===================================================================================
    // Submission List (UC17)
    // ===================================================================================

    private void submissionList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            String idParam = req.getParameter("assignmentId");
            if (idParam == null || idParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
                return;
            }
            int assignmentId = Integer.parseInt(idParam);
            Assignment assignment = service.getAssignmentById(assignmentId);
            if (assignment == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài tập");
                return;
            }
            // Teacher chỉ xem được bài tập mình tạo, ADMIN xem được hết.
            boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
            if (!isAdmin && assignment.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments?error=access-denied");
                return;
            }
            String search = req.getParameter("search");
            String status = req.getParameter("status");
            req.setAttribute("assignment", assignment);
            req.setAttribute("submissions", service.listSubmissionRows(assignmentId, search, status));
            req.getRequestDispatcher("/WEB-INF/views/assignment/submission-list.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "assignmentId không hợp lệ");
        } catch (Exception e) {
            log("Failed to load submission list", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    // ===================================================================================
    // Submission Detail (UC17)
    // ===================================================================================

    private void teacherSubmissionDetail(HttpServletRequest req, HttpServletResponse resp, String path)
            throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            Integer id = parseId(req.getParameter("id"));
            if (id == null) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
                return;
            }
            SubmissionService.TeacherSubmissionData detail;
            try {
                detail = submissionService.loadTeacherSubmissionDetail(id, user.getId(), user.getRole());
            } catch (SecurityException e) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments?error=access-denied");
                return;
            }
            if (detail == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài nộp");
                return;
            }
            if ("/teacher/submission/file".equals(path)) {
                if (detail.submission().getFileUrl() == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Bài nộp này không có file");
                    return;
                }
                SubmissionFileStorage.serve(resp, detail.submission().getFileUrl(),
                        "1".equals(req.getParameter("inline")));
                return;
            }

            req.setAttribute("submission", detail.submission());
            req.setAttribute("assignment", detail.assignment());
            req.setAttribute("student", detail.submitter());
            req.setAttribute("submissionGroup", detail.group());
            req.setAttribute("history", detail.history());
            req.setAttribute("latestId", detail.latestId());
            req.setAttribute("isLatest", detail.latest());
            req.setAttribute("evaluation", detail.evaluation());
            req.setAttribute("lateBy", detail.lateBy());
            req.setAttribute("fileName", detail.fileName());
            req.setAttribute("fileExists", detail.fileExists());
            req.setAttribute("filePdf", detail.filePdf());
            moveFlash(req);
            req.getRequestDispatcher("/WEB-INF/views/assignment/submission-detail.jsp").forward(req, resp);
        } catch (Exception e) {
            log("Failed to load submission detail", e);
            req.setAttribute("error", "Không thể tải chi tiết bài nộp. Vui lòng thử lại.");
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    // ===================================================================================
    // /evaluations - chấm điểm theo rubric (Assignment Feedback, Iteration 3) - giữ nguyên logic cũ
    // ===================================================================================

    /**
     * Mở biểu mẫu chấm điểm theo rubric; kiểm tra quyền và tải thông tin bài nộp, sinh viên, tiêu chí.
     */
    private void evaluationsGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            Integer sid = parseId(req.getParameter("submissionId"));
            Integer assignmentId = parseId(req.getParameter("assignmentId"));
            if (sid == null) {
                if (assignmentId != null) {
                    resp.sendRedirect(req.getContextPath() + "/teacher/submissions?assignmentId=" + assignmentId);
                } else {
                    resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
                }
                return;
            }

            Submission s = flowDAO.findSubmissionById(sid);
            if (s == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài nộp");
                return;
            }

            Assignment a = assignmentDAO.findById(s.getAssignmentId());
            if (a == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài tập");
                return;
            }

            boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
            if (!isAdmin && a.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments?error=access-denied");
                return;
            }

            Integer submitterId = s.getGroupId() != null ? s.getSubmitterId() : s.getStudentId();
            if (submitterId == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy người nộp bài");
                return;
            }
            User student = userDAO.findById(submitterId);
            Evaluation evaluation = flowDAO.findLatestEvaluation(sid);
            List<RubricCriterionDTO> criteria = service.getRubricCriteria(a.getAssignmentId());

            // Build map of existing scores if evaluated previously
            Map<String, Double> existingScores = new HashMap<>();
            Map<String, String> existingComments = new HashMap<>();
            if (evaluation != null && evaluation.getCriteriaList() != null) {
                for (CriterionScoreDTO cs : evaluation.getCriteriaList()) {
                    existingScores.put(cs.getCriterionId(), cs.getScore());
                    existingComments.put(cs.getCriterionId(), cs.getComment());
                }
            }

            req.setAttribute("submission", s);
            req.setAttribute("assignment", a);
            req.setAttribute("student", student);
            req.setAttribute("evaluation", evaluation);
            req.setAttribute("existingScores", existingScores);
            req.setAttribute("existingComments", existingComments);
            req.setAttribute("criteria", criteria);
            req.setAttribute("fileName", SubmissionFileStorage.displayName(s.getFileUrl()));
            req.setAttribute("fileExists", SubmissionFileStorage.exists(s.getFileUrl()));
            req.setAttribute("filePdf", SubmissionFileStorage.isPdf(s.getFileUrl()));
            req.getRequestDispatcher("/WEB-INF/views/assignment/evaluation.jsp").forward(req, resp);
        } catch (Exception e) {
            log("Failed to load evaluation form", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    /**
     * Thu thập điểm theo tiêu chí và phản hồi rồi gửi yêu cầu đánh giá tới service.
     */
    private void evaluationsPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        try {
            int sid = Integer.parseInt(req.getParameter("submissionId"));
            Submission s = flowDAO.findSubmissionById(sid);
            if (s == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài nộp");
                return;
            }

            Assignment a = assignmentDAO.findById(s.getAssignmentId());
            boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());
            if (!isAdmin && a.getTeacherId() != user.getId()) {
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments?error=access-denied");
                return;
            }

            Map<String, Double> scores = new HashMap<>();
            Map<String, String> comments = new HashMap<>();
            String[] ids = req.getParameterValues("criterionId");
            if (ids != null) {
                for (String id : ids) {
                    String scoreParam = req.getParameter("score_" + id);
                    if (scoreParam != null && !scoreParam.isBlank()) {
                        scores.put(id, Double.parseDouble(scoreParam.trim()));
                    }
                    String commentParam = req.getParameter("comment_" + id);
                    if (commentParam != null && !commentParam.isBlank()) {
                        comments.put(id, commentParam.trim());
                    }
                }
            }

            String generalFeedback = req.getParameter("feedback");
            service.evaluate(new EvaluationRequestDTO(sid, scores, comments, generalFeedback), user.getId());


            req.getSession().setAttribute("flashSuccess", "Rubric evaluation saved successfully.");
            resp.sendRedirect(req.getContextPath() + "/teacher/submission/detail?id=" + sid);
        } catch (Exception e) {
            log("Failed to save evaluation", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    // ===================================================================================
    // Tiện ích dùng chung
    // ===================================================================================

    private SessionUserDTO currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (SessionUserDTO) session.getAttribute("user");
    }

    /**
     * Chuyển thông báo flash từ session sang request (hiện một lần).
     */
    private void moveFlash(HttpServletRequest req) {
        HttpSession session = req.getSession();
        for (String name : new String[] {"flashSuccess", "flashError"}) {
            Object flash = session.getAttribute(name);
            if (flash != null) {
                req.setAttribute(name, flash);
                session.removeAttribute(name);
            }
        }
    }

    private Integer parseId(String v) {
        try {
            if (v == null || v.isBlank()) return null;
            int n = Integer.parseInt(v.trim());
            return n > 0 ? n : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
