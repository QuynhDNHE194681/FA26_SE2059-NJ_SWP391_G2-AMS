package com.example.ams.service;

import com.example.ams.dao.ExpertDashboardDAO;
import com.example.ams.dto.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpertDashboardService {

    private final ExpertDashboardDAO dashboardDAO;

    public ExpertDashboardService() {
        this(new ExpertDashboardDAO());
    }

    public ExpertDashboardService(ExpertDashboardDAO dashboardDAO) {
        this.dashboardDAO = dashboardDAO;
    }

    // author: HuyLQ
    public ExpertDashboardDTO loadDashboard(
        int expertId,
        String semesterValue,
        String subjectValue
    ) throws SQLException {
        int semesterId = parseOptionalId(semesterValue);
        int subjectId = parseOptionalId(subjectValue);
        List<ExpertSemesterDTO> semesters = dashboardDAO.findSemesters();
        if (semesters.isEmpty()) {
            if (semesterId != 0 || subjectId != 0) {
                throw new IllegalArgumentException("Invalid semester or subject.");
            }
            return ExpertDashboardDTO.empty();
        }
        if (semesterId == 0) {
            semesterId = chooseSemester(semesters, LocalDate.now());
        }
        ExpertSemesterDTO selected = null;
        for (ExpertSemesterDTO semester : semesters) {
            if (semester.getId() == semesterId) {
                selected = semester;
            }
        }
        if (selected == null) {
            throw new IllegalArgumentException("The selected semester does not exist.");
        }
        ExpertDashboardSnapshot snapshot = dashboardDAO.loadSnapshot(expertId, semesterId);
        List<ExpertSubjectDTO> filteredSubjects = new ArrayList<>();
        for (ExpertSubjectDTO subject : snapshot.getSubjects()) {
            if (subjectId == 0 || subject.getId() == subjectId) {
                filteredSubjects.add(subject);
            }
        }
        if (subjectId != 0 && filteredSubjects.isEmpty()) {
            throw new IllegalArgumentException("This subject is not assigned to you in the selected semester.");
        }
        List<ExpertTemplateDTO> filteredTemplates = new ArrayList<>();
        for (ExpertTemplateDTO template : snapshot.getTemplates()) {
            if (subjectId == 0 || template.getSubjectId() == subjectId) {
                filteredTemplates.add(template);
            }
        }
        return new ExpertDashboardDTO(
            semesters,
            snapshot.getSubjects(),
            filteredSubjects,
            filteredTemplates,
            semesterId,
            subjectId,
            selected.getName()
        );
    }

    // Uu tien hoc ky chua ngay hien tai; neu khong co thi lay ky moi nhat theo DAO da sap xep
    int chooseSemester(List<ExpertSemesterDTO> semesters, LocalDate today) {
        for (ExpertSemesterDTO semester : semesters) {
            if (!today.isBefore(semester.getStartDate()) && !today.isAfter(semester.getEndDate())) {
                return semester.getId();
            }
        }
        return semesters.get(0).getId();
    }

    // author: HuyLQ
    public int parseOptionalId(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            int id = Integer.parseInt(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Tra ve cung thong bao cho so am, du lieu chu va so qua lon
        }
        throw new IllegalArgumentException("Please select a valid filter ID.");
    }
}
