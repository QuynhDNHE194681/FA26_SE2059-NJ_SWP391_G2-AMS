package com.example.ams.dto;

// Dữ liệu template hiển thị ở bảng và trang chi tiết của Expert.
public final class ExpertTemplateDTO {

    private final int id;
    private final int subjectId;
    private final String subjectCode;
    private final String subjectName;
    private final String name;
    private final String description;
    private final String rubric;
    private final String status;
    private final String classCodes;
    private final java.time.LocalDateTime updatedAt;

    public ExpertTemplateDTO(
        int id,
        int subjectId,
        String subjectCode,
        String subjectName,
        String name,
        String description,
        String rubric,
        String status,
        String classCodes,
        java.time.LocalDateTime updatedAt
    ) {
        this.id = id;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.name = name;
        this.description = description;
        this.rubric = rubric;
        this.status = status;
        this.classCodes = classCodes;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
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

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getRubric() {
        return rubric;
    }

    public String getStatus() {
        return status;
    }

    public String getClassCodes() {
        return classCodes;
    }

    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getUpdatedAtText() {
        if (updatedAt == null) {
            return "Not updated yet";
        }
        java.time.format.DateTimeFormatter format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return updatedAt.format(format);
    }

    public String getStatusLabel() {
        if ("DRAFT".equalsIgnoreCase(status)) {
            return "Draft";
        } else if ("ACTIVE".equalsIgnoreCase(status)) {
            return "Active";
        } else if ("INACTIVE".equalsIgnoreCase(status)) {
            return "Inactive";
        }
        return status;
    }

    public String getStatusClass() {
        if ("DRAFT".equalsIgnoreCase(status)) {
            return "draft";
        } else if ("ACTIVE".equalsIgnoreCase(status)) {
            return "active";
        }
        return "neutral";
    }
}
