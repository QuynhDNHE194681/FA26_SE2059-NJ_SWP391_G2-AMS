package com.example.ams.controller;

import com.example.ams.dao.AdminDashboardDAO;
import com.example.ams.dto.ActivityDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/activities")
public class AdminActivityController extends HttpServlet {

    private static final int PAGE_SIZE = 25;
    private final AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole"))) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        int requestedPage = parsePage(request.getParameter("page"));
        try {
            long totalActivities = dashboardDAO.countActivities();
            int pageCount = Math.max(1, (int) Math.min(Integer.MAX_VALUE,
                    (totalActivities + PAGE_SIZE - 1) / PAGE_SIZE));
            int page = Math.min(requestedPage, pageCount);
            List<ActivityDTO> activities = dashboardDAO.findActivities((page - 1) * PAGE_SIZE, PAGE_SIZE);
            request.setAttribute("activities", activities);
            request.setAttribute("totalActivities", totalActivities);
            request.setAttribute("page", page);
            request.setAttribute("pageCount", pageCount);
            request.setAttribute("firstResult", totalActivities == 0 ? 0 : (page - 1) * PAGE_SIZE + 1);
            request.setAttribute("lastResult", Math.min((long) page * PAGE_SIZE, totalActivities));
        } catch (SQLException e) {
            getServletContext().log("Admin activity log could not be loaded", e);
            request.setAttribute("loadError", "Could not load activity history right now.");
            request.setAttribute("activities", List.of());
            request.setAttribute("totalActivities", 0L);
            request.setAttribute("page", 1);
            request.setAttribute("pageCount", 1);
            request.setAttribute("firstResult", 0);
            request.setAttribute("lastResult", 0);
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/activities.jsp").forward(request, response);
    }

    private int parsePage(String value) {
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
