package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table CLASSSTUDENT. */
public class ClassStudent {
    private Integer classStudentId;
    private Integer classId;
    private Integer studentId;
    private String status;

    public ClassStudent() {}

    public Integer getClassStudentId() { return classStudentId; }
    public void setClassStudentId(Integer classStudentId) { this.classStudentId = classStudentId; }
    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
