package com.example.ams.dto;

public record ImportErrorRow(int rowNumber, String username, String reason) {
    public int getRowNumber() { return rowNumber; }
    public String getUsername() { return username; }
    public String getReason() { return reason; }
}

