package com.example.ams.dto;

public final class ExpertSubjectAssignmentDTO {

    private final int subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final String status;

    public ExpertSubjectAssignmentDTO(int subjectId, String subjectCode, String subjectName, String status) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.status = status;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getStatus() {
        return status;
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }
}
