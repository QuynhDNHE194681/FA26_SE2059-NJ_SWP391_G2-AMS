package com.example.ams.dto;

// Các môn và template đọc trong cùng một giao dịch chỉ đọc.
public final class ExpertDashboardSnapshot {

    private final java.util.List<ExpertSubjectDTO> subjects;
    private final java.util.List<ExpertTemplateDTO> templates;

    public ExpertDashboardSnapshot(
        java.util.List<ExpertSubjectDTO> subjects,
        java.util.List<ExpertTemplateDTO> templates
    ) {
        this.subjects = subjects;
        this.templates = templates;
    }

    public java.util.List<ExpertSubjectDTO> getSubjects() {
        return subjects;
    }

    public java.util.List<ExpertTemplateDTO> getTemplates() {
        return templates;
    }
}
