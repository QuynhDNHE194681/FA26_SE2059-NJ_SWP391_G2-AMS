package com.example.ams.dto;

import java.time.LocalDateTime;

/** Một dòng trong bảng Assigned Assignments của màn My Class Detail. */
public class MyClassAssignmentDTO {
    private int assignmentId;
    private Integer groupId;
    private String groupName;
    private java.util.List<GroupMemberDTO> groupMembers = java.util.List.of();
    private String title;
    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private String assignmentStatus;
    private String scopeType;
    private Integer submissionId;
    private String submissionStatus;
    private LocalDateTime submittedAt;
    private String displayStatus;

    public Integer getGroupId() { return groupId; }
    public void setGroupId(Integer groupId) { this.groupId = groupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public java.util.List<GroupMemberDTO> getGroupMembers() { return groupMembers; }
    public void setGroupMembers(java.util.List<GroupMemberDTO> members) {
        this.groupMembers = members == null ? java.util.List.of() : members;
    }

    public int getAssignmentId() { return assignmentId; }
    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public String getAssignmentStatus() { return assignmentStatus; }
    public void setAssignmentStatus(String assignmentStatus) { this.assignmentStatus = assignmentStatus; }
    public String getScopeType() { return scopeType; }
    public void setScopeType(String scopeType) { this.scopeType = scopeType; }
    public Integer getSubmissionId() { return submissionId; }
    public void setSubmissionId(Integer submissionId) { this.submissionId = submissionId; }
    public String getSubmissionStatus() { return submissionStatus; }
    public void setSubmissionStatus(String submissionStatus) { this.submissionStatus = submissionStatus; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public String getDisplayStatus() { return displayStatus; }
    public void setDisplayStatus(String displayStatus) { this.displayStatus = displayStatus; }
}
