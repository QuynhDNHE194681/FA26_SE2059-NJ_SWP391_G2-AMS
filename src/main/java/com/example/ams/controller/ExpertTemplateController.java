package com.example.ams.controller;

import com.example.ams.dto.ExpertSubjectDTO;
import com.example.ams.dto.ExpertTemplateDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.service.ExpertTemplateService;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/expert/template")
public class ExpertTemplateController extends AbstractExpertController {

    private final ExpertTemplateService templateService;

    public ExpertTemplateController() {
        this(new ExpertTemplateService());
    }

    ExpertTemplateController(ExpertTemplateService templateService) {
        this.templateService = templateService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException
    {
        SessionUserDTO expert = requireExpert(request, response);
        if (expert == null) {
            return;
        }

        String idParam = request.getParameter("id");
        // Neu khong truyen id -> chuyen sang form tao moi Template
        if (idParam == null || idParam.isBlank()) {
            showCreateForm(request, response, expert);
            return;
        }

        try {
            int id = readTemplateId(request);
            ExpertTemplateDTO template = templateService.findTemplate(expert.getId(), id);
            if (template == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("templateName", template.getName());
            request.setAttribute("templateDescription", template.getDescription());
            request.setAttribute("templateRubric", template.getRubric());
            request.setAttribute("templateStatus", template.getStatus());
            showTemplate(request, response, expert, template);
        } catch (IllegalArgumentException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, error.getMessage());
        } catch (SQLException error) {
            log("Expert template could not be loaded", error);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException
    {
        request.setCharacterEncoding("UTF-8");
        SessionUserDTO expert = requireExpert(request, response);
        if (expert == null) {
            return;
        }
        if (!AuthFormUtil.validCsrf(request.getSession(false), request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Your form has expired. Please reload the page.");
            return;
        }

        String idParam = request.getParameter("id");
        // Neu id rong hoac bang 0 -> Thao tac tao moi
        if (idParam == null || idParam.isBlank() || "0".equals(idParam.trim())) {
            handleCreateTemplate(request, response, expert);
            return;
        }

        try {
            int id = readTemplateId(request);
            ExpertTemplateDTO template = templateService.findTemplate(expert.getId(), id);
            if (template == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            String rubric = request.getParameter("rubric");
            String status = request.getParameter("status");
            try {
                boolean updated = templateService.updateTemplate(expert.getId(), id, name, description, rubric, status);
                if (!updated) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/expert/template?id=" + id + "&saved=1");
            } catch (IllegalArgumentException error) {
                request.setAttribute("error", error.getMessage());
                request.setAttribute("templateName", name);
                request.setAttribute("templateDescription", description);
                request.setAttribute("templateRubric", rubric);
                request.setAttribute("templateStatus", status);
                showTemplate(request, response, expert, template);
            }
        } catch (IllegalArgumentException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, error.getMessage());
        } catch (SQLException error) {
            log("Expert template could not be updated", error);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response, SessionUserDTO expert)
        throws ServletException, IOException
    {
        prepareExpertView(request, expert);
        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("expertActivePage", "templates");
        request.setAttribute("isNew", true);
        try {
            List<ExpertSubjectDTO> assignedSubjects = templateService.findAssignedSubjects(expert.getId());
            request.setAttribute("assignedSubjects", assignedSubjects);
            if (request.getAttribute("templateStatus") == null) {
                request.setAttribute("templateStatus", "DRAFT");
            }
            request.getRequestDispatcher("/WEB-INF/views/dashboard/expert-template.jsp").forward(request, response);
        } catch (SQLException error) {
            log("Could not load assigned subjects for template creation", error);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private void handleCreateTemplate(HttpServletRequest request, HttpServletResponse response, SessionUserDTO expert)
        throws ServletException, IOException
    {
        String subjectIdParam = request.getParameter("subjectId");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String rubric = request.getParameter("rubric");
        String status = request.getParameter("status");

        int subjectId = 0;
        try {
            if (subjectIdParam != null && !subjectIdParam.isBlank()) {
                subjectId = Integer.parseInt(subjectIdParam.trim());
            }
        } catch (NumberFormatException ignored) {}

        try {
            int newTemplateId = templateService.createTemplate(
                expert.getId(),
                subjectId,
                name,
                description,
                rubric,
                status
            );
            if (newTemplateId > 0) {
                response.sendRedirect(request.getContextPath() + "/expert/templates?result=created");
                return;
            } else {
                request.setAttribute("error", "The selected subject is not assigned to you or invalid.");
            }
        } catch (IllegalArgumentException error) {
            request.setAttribute("error", error.getMessage());
        } catch (SQLException error) {
            log("Could not create template", error);
            request.setAttribute("error", "Database error occurred while creating template.");
        }

        // Neu gap loi, nap lai form va thong tin da nhap
        request.setAttribute("selectedSubjectId", subjectId);
        request.setAttribute("templateName", name);
        request.setAttribute("templateDescription", description);
        request.setAttribute("templateRubric", rubric);
        request.setAttribute("templateStatus", status);
        showCreateForm(request, response, expert);
    }

    private int readTemplateId(HttpServletRequest request) {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // MÃ£ khÃ´ng há»£p lá»‡ Ä‘Æ°á»£c tráº£ cÃ¹ng lá»—i 400, khÃ´ng cháº¡y truy váº¥n SQL.
        }
        throw new IllegalArgumentException("Invalid template ID.");
    }

    private void showTemplate(
        HttpServletRequest request,
        HttpServletResponse response,
        SessionUserDTO expert,
        ExpertTemplateDTO template
    ) throws ServletException, IOException {
        prepareExpertView(request, expert);
        response.setHeader("Cache-Control", "no-store");
        request.setAttribute("expertActivePage", "templates");
        request.setAttribute("template", template);
        request.getRequestDispatcher("/WEB-INF/views/dashboard/expert-template.jsp").forward(request, response);
    }
}
