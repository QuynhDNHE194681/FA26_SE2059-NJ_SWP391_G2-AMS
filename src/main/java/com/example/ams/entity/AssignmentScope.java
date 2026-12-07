package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table ASSIGNMENTSCOPE. */
public class AssignmentScope {
    private Integer scopeId;
    private Integer assignmentId;
    private Integer classId;
    private Integer groupId;
    private Integer studentId;
    private String scopeType;
    private String status;

    public AssignmentScope() {}

    public Integer getScopeId() { return scopeId; }
    public void setScopeId(Integer scopeId) { this.scopeId = scopeId; }
    public Integer getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Integer assignmentId) { this.assignmentId = assignmentId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Integer getGroupId() { return groupId; }
    public void setGroupId(Integer groupId) { this.groupId = groupId; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getScopeType() { return scopeType; }
    public void setScopeType(String scopeType) { this.scopeType = scopeType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
