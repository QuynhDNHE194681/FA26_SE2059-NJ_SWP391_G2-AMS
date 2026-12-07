package com.example.ams.dto;

public class ClassStudentDTO {
    private Integer classStudentId;
    private Integer classId;
    private Integer studentId;
    private String username;
    private String fullName;
    private String email;
    private String enrollmentStatus; // ACTIVE, INACTIVE
    private String userStatus;       // ACTIVE, INACTIVE, etc.
    private String note;             // Ghi chú cho sinh viên trong lớp

    public ClassStudentDTO() {}

    public ClassStudentDTO(Integer classStudentId, Integer classId, Integer studentId,
                           String username, String fullName, String email,
                           String enrollmentStatus, String userStatus) {
        this.classStudentId = classStudentId;
        this.classId = classId;
        this.studentId = studentId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.enrollmentStatus = enrollmentStatus;
        this.userStatus = userStatus;
    }

    public ClassStudentDTO(Integer classStudentId, Integer classId, Integer studentId,
                           String username, String fullName, String email,
                           String enrollmentStatus, String userStatus, String note) {
        this(classStudentId, classId, studentId, username, fullName, email, enrollmentStatus, userStatus);
        this.note = note;
    }

    public Integer getClassStudentId() { return classStudentId; }
    public void setClassStudentId(Integer classStudentId) { this.classStudentId = classStudentId; }

    public Integer getClassId() { return classId; }
    public void setClassId(Integer classId) { this.classId = classId; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEnrollmentStatus() { return enrollmentStatus; }
    public void setEnrollmentStatus(String enrollmentStatus) { this.enrollmentStatus = enrollmentStatus; }

    public String getUserStatus() { return userStatus; }
    public void setUserStatus(String userStatus) { this.userStatus = userStatus; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}

