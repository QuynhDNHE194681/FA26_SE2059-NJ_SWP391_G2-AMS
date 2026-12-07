package com.example.ams.dto;

import java.util.Map;

public record EvaluationRequestDTO(
        Integer submissionId,
        Map<String, Double> criteriaScores,
        Map<String, String> criteriaComments,
        String feedback
) {
    public EvaluationRequestDTO(Integer submissionId, Map<String, Double> criteriaScores, String feedback) {
        this(submissionId, criteriaScores, Map.of(), feedback);
    }
}