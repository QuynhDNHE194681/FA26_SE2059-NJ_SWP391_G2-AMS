package com.example.ams.dto;

public class ClassSubjectDTO {
    private int classId;
    private int subjectId;
    private String subjectCode;
    private String subjectName;
    private int teacherId;
    private String teacherName;
    private String teacherEmail;
    private String status;

    public ClassSubjectDTO() {}

    public ClassSubjectDTO(int classId, int subjectId, String subjectCode, String subjectName,
                           int teacherId, String teacherName, String status) {
        this.classId = classId;
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.status = status;
    }

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public String getTeacherEmail() { return teacherEmail; }
    public void setTeacherEmail(String teacherEmail) { this.teacherEmail = teacherEmail; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

