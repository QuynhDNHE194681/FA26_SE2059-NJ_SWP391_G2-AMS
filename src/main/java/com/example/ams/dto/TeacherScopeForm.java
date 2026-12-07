package com.example.ams.dto;

/** HuyLQ update: Du lieu scope rieng cua assignment nhan tu form Teacher */
public record TeacherScopeForm(
    Integer scopeId,
    String title,
    String objectives,
    String references,
    String criteria,
    String status
) {}
