package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.service.AssignmentVoteService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * UC19 Assignment Vote (một controller cho cả hai vai trò).
 * - /student/votes: sinh viên xem đề tài và vote / đổi vote.
 * - /teacher/votes: giáo viên chọn đề tài cho vote, đặt hạn, xem tổng phiếu.
 * Hai URL giữ tiền tố /student/ và /teacher/ để AuthenticationFilter vẫn phân quyền theo vai trò.
 */
@WebServlet({"/student/votes", "/teacher/votes"})
public class VoteController extends HttpServlet {

    private static final String STUDENT_VIEW = "/WEB-INF/views/student/assignment-vote.jsp";
    private static final String TEACHER_VIEW = "/WEB-INF/views/assignment/vote-manage.jsp";

    private final AssignmentVoteService service = new AssignmentVoteService();

    private boolean isTeacherPath(HttpServletRequest req) {
        return "/teacher/votes".equals(req.getServletPath());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        moveFlash(req);
        if (isTeacherPath(req)) {
            teacherGet(req, resp, user);
        } else {
            studentGet(req, resp, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO user = currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        if (isTeacherPath(req)) {
            teacherPost(req, resp, user);
        } else {
            studentPost(req, resp, user);
        }
    }

    // ------------------------- Sinh viên -------------------------

    private void studentGet(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO user)
            throws ServletException, IOException {
        Integer classId = parseId(req.getParameter("classId"));
        if (classId == null) {
            resp.sendRedirect(req.getContextPath() + "/classes");
            return;
        }
        try {
            req.setAttribute("votePage", service.loadStudentPage(classId, user.getId()));
            req.setAttribute("classId", classId);
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải màn hình vote. Vui lòng thử lại.");
        }
        req.getRequestDispatcher(STUDENT_VIEW).forward(req, resp);
    }

    private void studentPost(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO user)
            throws IOException {
        Integer classId = parseId(req.getParameter("classId"));
        Integer assignmentId = parseId(req.getParameter("assignmentId"));
        if (classId == null || assignmentId == null) {
            resp.sendRedirect(req.getContextPath() + "/classes");
            return;
        }
        try {
            AssignmentVoteService.Result r = service.vote(classId, assignmentId, user.getId());
            req.getSession().setAttribute(r.ok() ? "flashSuccess" : "flashError", r.message());
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Không thể ghi nhận vote. Vui lòng thử lại.");
        }
        resp.sendRedirect(req.getContextPath() + "/student/votes?classId=" + classId);
    }

    // ------------------------- Giáo viên -------------------------

    private void teacherGet(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO user)
            throws ServletException, IOException {
        try {
            Integer classId = parseId(req.getParameter("classId"));
            req.setAttribute("classes", service.listTeacherClasses(user.getId()));
            if (classId != null) {
                req.setAttribute("votePage", service.loadTeacherPage(classId, user.getId(), user.getRole()));
                req.setAttribute("classId", classId);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Không thể tải màn hình quản lý vote. Vui lòng thử lại.");
        }
        req.getRequestDispatcher(TEACHER_VIEW).forward(req, resp);
    }

    private void teacherPost(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO user)
            throws IOException {
        Integer classId = parseId(req.getParameter("classId"));
        if (classId == null) {
            resp.sendRedirect(req.getContextPath() + "/teacher/votes");
            return;
        }
        String back = req.getContextPath() + "/teacher/votes?classId=" + classId;
        try {
            List<Integer> enabled = new ArrayList<>();
            String[] ids = req.getParameterValues("assignmentId");
            if (ids != null) {
                for (String s : ids) {
                    Integer id = parseId(s);
                    if (id != null) enabled.add(id);
                }
            }
            LocalDateTime deadline = null;
            String d = req.getParameter("voteDeadline");
            if (d != null && !d.isBlank()) {
                try {
                    deadline = LocalDateTime.parse(d.trim());
                } catch (Exception ex) {
                    req.getSession().setAttribute("flashError", "Hạn vote không hợp lệ.");
                    resp.sendRedirect(back);
                    return;
                }
            }
            AssignmentVoteService.Result r = service.saveSettings(classId, user.getId(), user.getRole(), enabled, deadline);
            req.getSession().setAttribute(r.ok() ? "flashSuccess" : "flashError", r.message());
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Không thể lưu cấu hình vote. Vui lòng thử lại.");
        }
        resp.sendRedirect(back);
    }

    // ------------------------- Tiện ích -------------------------

    private SessionUserDTO currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (SessionUserDTO) s.getAttribute("user");
    }

    private void moveFlash(HttpServletRequest req) {
        HttpSession session = req.getSession();
        for (String k : new String[]{"flashSuccess", "flashError"}) {
            Object v = session.getAttribute(k);
            if (v != null) {
                req.setAttribute(k, v);
                session.removeAttribute(k);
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