package com.example.ams.controller;

import com.example.ams.dao.AdminSettingsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller to view the academic curriculum (Semesters & Subjects catalog):
 * Accessible by all authenticated users (Students, Teachers, Experts, Admins).
 */
@WebServlet(urlPatterns = {"/curriculum", "/settings"})
public class CurriculumController extends HttpServlet {

    private final AdminSettingsDAO adminSettingsDAO = new AdminSettingsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        try {
            // Load semesters and curriculum subjects
            try {
                req.setAttribute("semesters", adminSettingsDAO.findSemesters());
                req.setAttribute("subjects", adminSettingsDAO.findSubjects());
            } catch (Exception ex) {
                getServletContext().log("Could not load semesters or subjects in CurriculumController", ex);
            }

            // Active tab (default: semesters)
            String tab = req.getParameter("tab");
            req.setAttribute("activeTab", (tab != null && !tab.isBlank()) ? tab : "semesters");

            req.getRequestDispatcher("/WEB-INF/views/curriculum.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/curriculum");
    }
}

