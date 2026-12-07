package com.example.ams.entity;

import com.example.ams.dto.ClassSubjectDTO;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ClassEntity {
    private int classId;
    private int teacherId;
    private Integer semesterId;
    private Integer subjectId;
    private String classCode;
    private String className;
    private String description;
    private String status;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    private int studentCount;
    private int groupCount;
    private int assignmentCount;
    private String teacherName;
    private String semesterName;
    private String subjectCode;
    private String subjectName;

    // Danh sách môn học và giảng viên phụ trách môn của lớp (hỗ trợ 1 lớp nhiều môn)
    private List<ClassSubjectDTO> subjectList = new ArrayList<>();

    public ClassEntity() {
    }

    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public int getGroupCount() {
        return groupCount;
    }

    public void setGroupCount(int groupCount) {
        this.groupCount = groupCount;
    }

    public int getAssignmentCount() {
        return assignmentCount;
    }

    public void setAssignmentCount(int assignmentCount) {
        this.assignmentCount = assignmentCount;
    }

    public Integer getSemesterId() { return semesterId; }
    public void setSemesterId(Integer semesterId) { this.semesterId = semesterId; }

    public String getSemesterName() { return semesterName; }
    public void setSemesterName(String semesterName) { this.semesterName = semesterName; }

    public Integer getSubjectId() { return subjectId; }
    public void setSubjectId(Integer subjectId) { this.subjectId = subjectId; }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public List<ClassSubjectDTO> getSubjectList() {
        return subjectList;
    }

    public void setSubjectList(List<ClassSubjectDTO> subjectList) {
        this.subjectList = subjectList != null ? subjectList : new ArrayList<>();
    }
}
