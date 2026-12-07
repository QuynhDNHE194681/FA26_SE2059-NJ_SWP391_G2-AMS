package com.example.ams.dto;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Model dành riêng cho JSP; không thực hiện SQL và không đọc HttpSession.
public final class ExpertDashboardDTO {

    private final List<ExpertSemesterDTO> semesters;
    private final List<ExpertSubjectDTO> subjects;
    private final List<ExpertSubjectDTO> chartSubjects;
    private final List<ExpertTemplateDTO> templates;
    private final List<ExpertTemplateDTO> recentTemplates;
    private final int semesterId;
    private final int subjectId;
    private final String semesterName;
    private final long classCount;
    private final long draftCount;
    private final long chartMaximum;

    public ExpertDashboardDTO(
        List<ExpertSemesterDTO> semesters,
        List<ExpertSubjectDTO> subjects,
        List<ExpertSubjectDTO> chartSubjects,
        List<ExpertTemplateDTO> templates,
        int semesterId,
        int subjectId,
        String semesterName
    ) {
        this.semesters = List.copyOf(semesters);
        this.subjects = List.copyOf(subjects);
        this.chartSubjects = List.copyOf(chartSubjects);
        this.templates = List.copyOf(templates);
        int recentCount = Math.min(8, templates.size());
        this.recentTemplates = List.copyOf(templates.subList(0, recentCount));
        this.semesterId = semesterId;
        this.subjectId = subjectId;
        this.semesterName = semesterName;
        long classes = 0;
        Set<Integer> classIds = new HashSet<>();
        long drafts = 0;
        long maximum = 1;
        for (ExpertSubjectDTO subject : chartSubjects) {
            // Một lớp có thể chứa nhiều môn; chỉ cộng một lần theo ID của lớp.
            if (subject.getClassIds().isEmpty()) {
                classes = classes + subject.getClassCount();
            } else {
                classIds.addAll(subject.getClassIds());
            }
            drafts = drafts + subject.getDraftCount();
            if (subject.getTemplateCount() > maximum) {
                maximum = subject.getTemplateCount();
            }
        }
        this.classCount = classes + classIds.size();
        this.draftCount = drafts;
        this.chartMaximum = maximum;
    }

    public List<ExpertSemesterDTO> getSemesters() {
        return semesters;
    }

    public List<ExpertSubjectDTO> getSubjects() {
        return subjects;
    }

    public List<ExpertSubjectDTO> getChartSubjects() {
        return chartSubjects;
    }

    public List<ExpertTemplateDTO> getTemplates() {
        return templates;
    }

    public List<ExpertTemplateDTO> getRecentTemplates() {
        return recentTemplates;
    }

    public int getSemesterId() {
        return semesterId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public int getSubjectCount() {
        return chartSubjects.size();
    }

    public long getClassCount() {
        return classCount;
    }

    public int getTemplateCount() {
        return templates.size();
    }

    public long getDraftCount() {
        return draftCount;
    }

    public long getChartMaximum() {
        return chartMaximum;
    }

    public static ExpertDashboardDTO empty() {
        return new ExpertDashboardDTO(List.of(), List.of(), List.of(), List.of(), 0, 0, "No semesters available");
    }
}
