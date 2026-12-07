package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table GROUPSTUDENT. */
public class GroupStudent {
    private Integer groupStudentId;
    private Integer groupId;
    private Integer classStudentId;
    private String status;

    public GroupStudent() {}

    public Integer getGroupStudentId() { return groupStudentId; }
    public void setGroupStudentId(Integer groupStudentId) { this.groupStudentId = groupStudentId; }
    public Integer getGroupId() { return groupId; }
    public void setGroupId(Integer groupId) { this.groupId = groupId; }
    public Integer getClassStudentId() { return classStudentId; }
    public void setClassStudentId(Integer classStudentId) { this.classStudentId = classStudentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
