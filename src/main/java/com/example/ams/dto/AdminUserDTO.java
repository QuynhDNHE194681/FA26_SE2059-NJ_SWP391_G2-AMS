package com.example.ams.dto;

import java.sql.Timestamp;

public class AdminUserDTO {

    private final int id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String role;
    private final String status;
    private final Timestamp createdAt;
    private final Timestamp updatedAt;

    public AdminUserDTO(int id, String username, String email, String fullName,
                        String role, String status, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
}
