package com.example.ams.service;

import com.example.ams.dao.ExpertTemplateCreateDAO;
import com.example.ams.util.StudentWorkflowValidationUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

/** HuyLQ update: Validate rubric co tong diem chinh xac 10 truoc khi tao template */
public class ExpertTemplateCreateService {

    private final ExpertTemplateCreateDAO dao = new ExpertTemplateCreateDAO();

    /** HuyLQ update: Lay danh sach mon hop le cho form */
    public List<Map<String, Object>> subjects(int expertId) throws SQLException {
        return dao.subjects(expertId);
    }

    /** HuyLQ update: Validate ten tieu chi diem va tong bang BigDecimal roi tao JSON rubric */
    public static String rubric(String[] names, String[] points) {
        if (
            names == null || points == null || names.length == 0 || names.length != points.length || names.length > 30
        ) throw new IllegalArgumentException("Enter between 1 and 30 rubric criteria.");
        Set<String> unique = new HashSet<>();
        List<Map<String, Object>> criteria = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < names.length; i++) {
            String name = StudentWorkflowValidationUtil.required(names[i], "Enter a criterion name.", 200);
            if (!unique.add(name.toLowerCase(Locale.ROOT))) throw new IllegalArgumentException(
                "Criterion names must be unique."
            );
            BigDecimal score;
            try {
                if (
                    points[i] == null || !points[i].matches("(?:0|[1-9]\\d?)(?:\\.\\d{1,2})?")
                ) throw new NumberFormatException();
                score = new BigDecimal(points[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Enter valid criterion points with up to two decimal places.");
            }
            if (score.signum() <= 0 || score.compareTo(BigDecimal.TEN) > 0) throw new IllegalArgumentException(
                "Each criterion must have more than 0 and at most 10 points."
            );
            total = total.add(score);
            criteria.add(Map.of("criterionId", "C" + (i + 1), "criterionName", name, "maxPoints", score));
        }
        if (total.compareTo(BigDecimal.TEN) != 0) throw new IllegalArgumentException(
            "The total is incorrect. Please recalculate the points so the total equals 10."
        );
        try {
            String json = new ObjectMapper().writeValueAsString(criteria);
            if (json.length() > 5000) throw new IllegalArgumentException("Rubric must be 5,000 characters or fewer.");
            return json;
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to read the rubric.", e);
        }
    }

    /** HuyLQ update: Validate tat ca truong truoc khi gui DAO */
    public int create(
        int expertId,
        String subject,
        String name,
        String description,
        String status,
        String[] names,
        String[] points
    ) throws SQLException {
        int subjectId = StudentWorkflowValidationUtil.positiveId(subject, "Subject");
        name = StudentWorkflowValidationUtil.required(name, "Enter a template name.", 200);
        description = StudentWorkflowValidationUtil.required(description, "Enter a description.", 1000);
        if (!"DRAFT".equals(status) && !"ACTIVE".equals(status)) throw new IllegalArgumentException(
            "Select Draft or Active availability."
        );
        return dao.create(expertId, subjectId, name, description, rubric(names, points), status);
    }
}
