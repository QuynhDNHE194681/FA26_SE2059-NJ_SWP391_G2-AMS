package com.example.ams.dto;

import java.time.LocalDate;

public class AdminSemesterDTO {
    private final int id;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String status;
    private final String description;

    public AdminSemesterDTO(int id, String name, LocalDate startDate, LocalDate endDate, String status) {
        this(id,name,startDate,endDate,status,null);
    }
    public AdminSemesterDTO(int id, String name, LocalDate startDate, LocalDate endDate, String status, String description) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public String getDescription() { return description; }
}
