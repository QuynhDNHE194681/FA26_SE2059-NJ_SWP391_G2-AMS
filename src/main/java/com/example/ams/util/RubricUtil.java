package com.example.ams.util;

import com.example.ams.dto.CriterionScoreDTO;
import com.example.ams.dto.RubricCriterionDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RubricUtil {

    private static final ObjectMapper M = new ObjectMapper();
    private static final Pattern TEXT_CRITERION_PATTERN = Pattern.compile("^\\s*(.+?)\\s+(\\d+(?:\\.\\d+)?)\\s*$");

    private RubricUtil() {
    }

    /**
     * Parses rubric from either JSON string or legacy delimited text (e.g., 'Functionality 4; Code quality 2; Testing 2; Documentation 2').
     */
    public static List<RubricCriterionDTO> parse(String rubric) {
        if (rubric == null || rubric.isBlank()) return List.of();
        String trimmed = rubric.trim();

        // 1. Try parsing as JSON first
        if (trimmed.startsWith("[")) {
            try {
                return M.readValue(trimmed, new TypeReference<List<RubricCriterionDTO>>() {});
            } catch (Exception ignored) {
                // fallback to text parser below
            }
        }

        // 2. Parse delimited text format: "Item A 4; Item B 2" or line breaks
        List<RubricCriterionDTO> list = new ArrayList<>();
        String[] parts = trimmed.split("[;\\n]+");
        int idx = 1;
        for (String part : parts) {
            String p = part.trim();
            if (p.isEmpty()) continue;

            Matcher matcher = TEXT_CRITERION_PATTERN.matcher(p);
            if (matcher.find()) {
                String name = matcher.group(1).trim();
                double pts = Double.parseDouble(matcher.group(2));
                list.add(new RubricCriterionDTO("C" + idx, name, pts));
            } else {
                // If no number found, default to 1 point
                list.add(new RubricCriterionDTO("C" + idx, p, 1.0));
            }
            idx++;
        }
        return list;
    }

    public static double max(List<RubricCriterionDTO> c) {
        if (c == null) return 0;
        return c.stream().mapToDouble(RubricCriterionDTO::maxPoints).sum();
    }

    /**
     * Serializes any object (such as List<CriterionScoreDTO>) into JSON string.
     */
    public static String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return M.writeValueAsString(obj);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses JSON string into List of CriterionScoreDTO.
     */
    public static List<CriterionScoreDTO> parseCriteriaScores(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return M.readValue(json.trim(), new TypeReference<List<CriterionScoreDTO>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}