package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.service.ExpertTemplateCreateService;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/expert/template/create")
public class ExpertTemplateCreateController extends AbstractExpertController {

    private final ExpertTemplateCreateService service = new ExpertTemplateCreateService();

    /** HuyLQ update: Hien form tao template va cac tieu chi mac dinh */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SessionUserDTO expert = requireExpert(req, resp);
        if (expert == null) return;
        req.setAttribute(
            "criteria",
            List.of(
                Map.of("name", "Functionality", "points", "4"),
                Map.of("name", "Code quality", "points", "3"),
                Map.of("name", "Testing & documentation", "points", "3")
            )
        );
        show(req, resp, expert);
    }

    /** HuyLQ update: Kiem tra CSRF tao template va giu du lieu khi validate that bai */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        SessionUserDTO expert = requireExpert(req, resp);
        if (expert == null) return;
        if (!AuthFormUtil.validCsrf(req.getSession(false), req.getParameter("csrfToken"))) {
            resp.sendError(403, "Your form has expired. Reload the page.");
            return;
        }
        try {
            service.create(
                expert.getId(),
                req.getParameter("subjectId"),
                req.getParameter("name"),
                req.getParameter("description"),
                req.getParameter("status"),
                req.getParameterValues("criterionName"),
                req.getParameterValues("criterionPoints")
            );
            resp.sendRedirect(req.getContextPath() + "/expert/templates?result=created");
            return;
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            log("Could not create expert template", e);
            req.setAttribute("error", "Could not save the template. Please try again.");
        }
        String[] names = req.getParameterValues("criterionName"),
            points = req.getParameterValues("criterionPoints");
        List<Map<String, String>> criteria = new ArrayList<>();
        if (names != null) for (int i = 0; i < Math.min(names.length, 30); i++) criteria.add(
            Map.of("name", names[i], "points", points != null && i < points.length ? points[i] : "")
        );
        req.setAttribute("criteria", criteria);
        show(req, resp, expert);
    }

    /** HuyLQ update: Chuan bi du lieu view va CSRF cho form Expert */
    private void show(HttpServletRequest req, HttpServletResponse resp, SessionUserDTO expert)
        throws ServletException, IOException
    {
        prepareExpertView(req, expert);
        req.setAttribute("expertActivePage", "templates");
        resp.setHeader("Cache-Control", "no-store");
        try {
            req.setAttribute("subjects", service.subjects(expert.getId()));
        } catch (SQLException e) {
            log("Could not load expert subjects", e);
            resp.sendError(503, "Unable to load assigned subjects.");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard/expert-template-create.jsp").forward(req, resp);
    }
}
