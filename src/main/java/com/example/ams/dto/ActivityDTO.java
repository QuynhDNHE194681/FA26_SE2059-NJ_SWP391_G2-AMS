package com.example.ams.dto;

public class ActivityDTO {

    private final String time;
    private final String action;
    private final String username;
    private final String detail;

    public ActivityDTO(String time, String action, String username, String detail) {
        this.time = time;
        this.action = action;
        this.username = username;
        this.detail = detail;
    }

    public String getTime() { return time; }
    public String getAction() { return action; }
    public String getUsername() { return username; }
    public String getDetail() { return detail; }
}
