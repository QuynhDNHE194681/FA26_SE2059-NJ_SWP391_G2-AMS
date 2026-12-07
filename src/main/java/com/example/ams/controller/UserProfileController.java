package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.UserProfileDTO;
import com.example.ams.service.AccountValidationException;
import com.example.ams.service.UserProfileService;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Dieu phoi trang ho so; chi cho sua ho ten cua tai khoan dang dang nhap */
@WebServlet("/profile")
public class UserProfileController extends HttpServlet {

    private final UserProfileService profileService;

    public UserProfileController() {
        this(new UserProfileService());
    }

    UserProfileController(UserProfileService profileService) {
        this.profileService = profileService;
    }

    /**
     * Mo ho so, tao CSRF, lay DTO va hien thi thong bao sau khi luu
     * Link security cu duoc chuyen sang trang doi mat khau rieng
     * account-menu.jsp --> UserProfileService.java --> profile.jsp.
     */
    @Override
    // author: HuyLQ
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer userId = signedInUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        if ("security".equals(req.getParameter("tab"))) {
            resp.sendRedirect(req.getContextPath() + "/auth/change");
            return;
        }
        HttpSession session = req.getSession(false);
        req.setAttribute("notice", session.getAttribute("profileSuccess"));
        session.removeAttribute("profileSuccess");
        req.setAttribute("editingProfile", "true".equals(req.getParameter("edit")));
        showProfile(req, resp, userId);
    }

    /**
     * Kiem tra phien va CSRF, chi doc fullName, goi Service roi cap nhat DTO trong session
     * ID nguoi dung luon lay tu session; cac truong email, username va role gui them bi bo qua
     * profile.jsp / profile.js --> UserProfileService.java --> SessionUserDTO.java --> GET /profile.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        Integer userId = signedInUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        HttpSession session = req.getSession(false);
        if (!AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form has expired. Please refresh the page.");
            return;
        }
        if (!"update_profile".equals(req.getParameter("action"))) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid update request.");
            return;
        }
        try {
            UserProfileDTO profile = profileService.updateFullName(userId, req.getParameter("fullName"));
            session.setAttribute("user", new SessionUserDTO(profile));
            session.setAttribute("fullName", profile.getFullName());
            session.setAttribute("profileSuccess", "Profile changes saved successfully.");
            resp.sendRedirect(req.getContextPath() + "/profile");
        } catch (AccountValidationException e) {
            req.setAttribute("fullNameError", e.getMessage());
            req.setAttribute("fullNameDraft", req.getParameter("fullName"));
            req.setAttribute("editingProfile", true);
            showProfile(req, resp, userId);
        } catch (IllegalStateException e) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/auth/login");
        } catch (Exception e) {
            getServletContext().log("Could not update the current user's full name", e);
            req.setAttribute("error", "Unable to save changes. Please try again later.");
            req.setAttribute("fullNameDraft", req.getParameter("fullName"));
            req.setAttribute("editingProfile", true);
            showProfile(req, resp, userId);
        }
    }

    /** Lay ID hop le tu session hien tai, khong tao session moi cho khach chua dang nhap */
    // author: HuyLQ
    private Integer signedInUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute("userId");
        if (value instanceof Number number && number.intValue() > 0) {
            return number.intValue();
        }
        return null;
    }

    /**
     * Chuan bi du lieu hien thi va xu ly loi doc database bang thong bao chung
     * UserProfileService.java --> UserProfileDTO.java --> profile.jsp.
     */
    private void showProfile(HttpServletRequest req, HttpServletResponse resp, int userId)
        throws ServletException, IOException
    {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        req.setAttribute("csrfToken", AuthFormUtil.csrf(req.getSession(false)));
        try {
            UserProfileDTO profile = profileService.getProfile(userId);
            req.setAttribute("profile", profile);
            if ("EXPERT".equals(profile.getRole())) {
                req.setAttribute("dashboardPath", "/expert/dashboard");
            } else {
                req.setAttribute("dashboardPath", "/dashboard");
            }
        } catch (IllegalStateException e) {
            req.getSession(false).invalidate();
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        } catch (Exception e) {
            getServletContext().log("Could not load the current user's profile", e);
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            req.setAttribute("loadError", "Unable to load profile. Please try again later.");
        }
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
    }
}
