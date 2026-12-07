package com.example.ams.dto;

public class AdminDashboardDTO {

    private final long totalUsers;
    private final long activeUsers;
    private final Integer userGrowthPercent;   // null nếu chưa đủ dữ liệu để so sánh
    private final long totalSubjects;
    private final long subjectCategories;
    private final long totalTemplates;
    private final int templateUsagePercent;
    private final long totalClasses;
    private final long activeClasses;
    private final long totalSubmissions;

    public AdminDashboardDTO(long totalUsers, long activeUsers, Integer userGrowthPercent,
                             long totalSubjects, long subjectCategories,
                             long totalTemplates, int templateUsagePercent,
                             long totalClasses, long activeClasses, long totalSubmissions) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.userGrowthPercent = userGrowthPercent;
        this.totalSubjects = totalSubjects;
        this.subjectCategories = subjectCategories;
        this.totalTemplates = totalTemplates;
        this.templateUsagePercent = templateUsagePercent;
        this.totalClasses = totalClasses;
        this.activeClasses = activeClasses;
        this.totalSubmissions = totalSubmissions;
    }

    public static AdminDashboardDTO empty() {
        return new AdminDashboardDTO(0, 0, null, 0, 0, 0, 0, 0, 0, 0);
    }

    public long getTotalUsers() { return totalUsers; }
    public long getActiveUsers() { return activeUsers; }
    public Integer getUserGrowthPercent() { return userGrowthPercent; }
    public long getTotalSubjects() { return totalSubjects; }
    public long getSubjectCategories() { return subjectCategories; }
    public long getTotalTemplates() { return totalTemplates; }
    public int getTemplateUsagePercent() { return templateUsagePercent; }
    public long getTotalClasses() { return totalClasses; }
    public long getActiveClasses() { return activeClasses; }
    public long getTotalSubmissions() { return totalSubmissions; }
}
