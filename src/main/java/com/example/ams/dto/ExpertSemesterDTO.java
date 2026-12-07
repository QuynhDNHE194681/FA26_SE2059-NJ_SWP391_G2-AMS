package com.example.ams.dto;

// Lựa chọn học kỳ của bộ lọc Expert Dashboard.
public final class ExpertSemesterDTO {

    private final int id;
    private final String name;
    private final java.time.LocalDate startDate;
    private final java.time.LocalDate endDate;

    public ExpertSemesterDTO(int id, String name, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public java.time.LocalDate getStartDate() {
        return startDate;
    }

    public java.time.LocalDate getEndDate() {
        return endDate;
    }
}
