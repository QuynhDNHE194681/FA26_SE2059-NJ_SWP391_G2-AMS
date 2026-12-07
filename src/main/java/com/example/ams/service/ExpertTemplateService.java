package com.example.ams.service;

import com.example.ams.dao.ExpertDashboardDAO;
import com.example.ams.dto.ExpertSubjectDTO;
import com.example.ams.dto.ExpertTemplateDTO;
import java.sql.SQLException;
import java.util.List;

public class ExpertTemplateService {

    private final ExpertDashboardDAO templateDAO;

    public ExpertTemplateService() {
        this(new ExpertDashboardDAO());
    }

    public ExpertTemplateService(ExpertDashboardDAO templateDAO) {
        this.templateDAO = templateDAO;
    }

    //ExpertTemplateController.java --> ExpertDashboardDAO.java.findTemplate() --> expert-template.jsp
    public ExpertTemplateDTO findTemplate(int expertId, int templateId) throws SQLException {
        return templateDAO.findTemplate(expertId, templateId);
    }

    // Kiểm tra độ dài đúng các cột database trước khi cập nhật bằng PreparedStatement.
    //expert-template.jsp --> ExpertTemplateController.java --> ExpertDashboardDAO.java.updateTemplate()
    public boolean updateTemplate(
        int expertId,
        int templateId,
        String name,
        String description,
        String rubric,
        String status
    ) throws SQLException {
        if (name == null || name.isBlank() || name.trim().length() > 200) {
            throw new IllegalArgumentException("Enter a template name of up to 200 characters.");
        }
        if (description != null && description.length() > 1000) {
            throw new IllegalArgumentException("Description must be 1,000 characters or fewer.");
        }
        if (rubric != null && rubric.length() > 5000) {
            throw new IllegalArgumentException("Rubric must be 5,000 characters or fewer.");
        }
        if (!"DRAFT".equals(status) && !"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new IllegalArgumentException("Invalid template status.");
        }
        return templateDAO.updateTemplate(expertId, templateId, name.trim(), description, rubric, status);
    }

    public List<ExpertSubjectDTO> findAssignedSubjects(int expertId) throws SQLException {
        return templateDAO.findAssignedSubjects(expertId);
    }

    public int createTemplate(
        int expertId,
        int subjectId,
        String name,
        String description,
        String rubric,
        String status
    ) throws SQLException {
        if (subjectId <= 0) {
            throw new IllegalArgumentException("Please select a subject.");
        }
        if (name == null || name.isBlank() || name.trim().length() > 200) {
            throw new IllegalArgumentException("Enter a template name of up to 200 characters.");
        }
        if (description != null && description.length() > 1000) {
            throw new IllegalArgumentException("Description must be 1,000 characters or fewer.");
        }
        if (rubric != null && rubric.length() > 5000) {
            throw new IllegalArgumentException("Rubric must be 5,000 characters or fewer.");
        }
        if (!"DRAFT".equals(status) && !"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new IllegalArgumentException("Invalid template status.");
        }
        return templateDAO.createTemplate(expertId, subjectId, name.trim(), description, rubric, status);
    }
}
