package com.example.ams.dto;

import java.util.List;

// Một môn được phân công và số liệu trong học kỳ đang chọn.
public final class ExpertSubjectDTO {

    private final int id;
    private final String code;
    private final String name;
    private final long classCount;
    private final long templateCount;
    private final long draftCount;
    private final String classCodes;
    private final List<Integer> classIds;

    public ExpertSubjectDTO(
        int id,
        String code,
        String name,
        long classCount,
        long templateCount,
        long draftCount,
        String classCodes
    ) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.classCount = classCount;
        this.templateCount = templateCount;
        this.draftCount = draftCount;
        this.classCodes = classCodes;
        this.classIds = List.of();
    }

    /** Giữ ID lớp để tổng Dashboard không đếm lặp một lớp có nhiều môn. */
    //ExpertDashboardDAO.java --> ExpertDashboardDTO.java --> expertdashboard.jsp.
    public ExpertSubjectDTO(
        int id,
        String code,
        String name,
        List<Integer> classIds,
        long templateCount,
        long draftCount,
        String classCodes
    ) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.classIds = List.copyOf(classIds);
        this.classCount = classIds.size();
        this.templateCount = templateCount;
        this.draftCount = draftCount;
        this.classCodes = classCodes;
    }

    public List<Integer> getClassIds() {
        return classIds;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public long getClassCount() {
        return classCount;
    }

    public long getTemplateCount() {
        return templateCount;
    }

    public long getDraftCount() {
        return draftCount;
    }

    public String getClassCodes() {
        return classCodes;
    }
}
