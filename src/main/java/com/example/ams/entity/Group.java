package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table GROUPENTITY. */
public class Group {
    private Integer groupId;
    private Integer classId;
    private String groupName;
    private String description;
    private String status;
    private int memberCount;
    private java.util.List<com.example.ams.dto.ClassStudentDTO> members = new java.util.ArrayList<>();

    public Group() {}

    public Integer getGroupId() { return groupId; }
    public void setGroupId(Integer groupId) { this.groupId = groupId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getMemberCount() { return memberCount; }
    public void setMemberCount(int memberCount) { this.memberCount = memberCount; }
    public java.util.List<com.example.ams.dto.ClassStudentDTO> getMembers() { return members; }
    public void setMembers(java.util.List<com.example.ams.dto.ClassStudentDTO> members) { this.members = members; }
}
