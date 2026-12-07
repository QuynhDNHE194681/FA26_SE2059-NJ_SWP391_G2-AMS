package com.example.ams.util;

import com.example.ams.dao.StudentWorkflowDAO;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import java.util.*;

public final class StudentWorkflowViewUtil {

    private StudentWorkflowViewUtil() {}

    /** HuyLQ update: Kiem tra bo loc lop mon va chuan bi luong chon theo thu tu */
    public static Integer[] prepare(HttpServletRequest request, int studentId) throws SQLException {
        var dao = new StudentWorkflowDAO();
        var classes = dao.classes(studentId);
        Integer classId = StudentWorkflowValidationUtil.optionalPositiveId(request.getParameter("classId"), "classId");
        Integer subjectId = StudentWorkflowValidationUtil.optionalPositiveId(
            request.getParameter("subjectId"),
            "subjectId"
        );
        if (classId != null && classes.stream().noneMatch(row -> ((Number) row.get("id")).intValue() == classId)) {
            throw new IllegalArgumentException("Class is not available to your account.");
        }
        var subjects = classId == null ? List.<Map<String, Object>>of() : dao.subjects(studentId, classId);
        if (
            subjectId != null &&
            (classId == null || subjects.stream().noneMatch(row -> ((Number) row.get("id")).intValue() == subjectId))
        ) {
            throw new IllegalArgumentException("Select a subject in the selected class.");
        }
        request.setAttribute("workflowClasses", classes);
        request.setAttribute("workflowSubjects", subjects);
        request.setAttribute("selectedClassId", classId);
        request.setAttribute("selectedSubjectId", subjectId);
        return new Integer[] { classId, subjectId };
    }
}
