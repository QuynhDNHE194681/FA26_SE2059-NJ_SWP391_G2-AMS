package com.example.ams.dto;

/** Mang thông tin lớp sinh viên đang tham gia và nhóm được xếp (nếu có) để hiển thị trên dashboard. */
public class StudentClassGroupDTO {
    private int classId;
    private String classCode;
    private String className;
    private String groupName;

    /** Lấy giá trị thuộc tính ClassId của thông tin lớp và nhóm của sinh viên. */
    public int getClassId() { return classId; }
    /** Gán giá trị cho thuộc tính ClassId của DTO lớp và nhóm của sinh viên. */
    public void setClassId(int classId) { this.classId = classId; }
    /** Lấy giá trị thuộc tính ClassCode của thông tin lớp và nhóm của sinh viên. */
    public String getClassCode() { return classCode; }
    /** Gán giá trị cho thuộc tính ClassCode của DTO lớp và nhóm của sinh viên. */
    public void setClassCode(String classCode) { this.classCode = classCode; }
    /** Lấy giá trị thuộc tính ClassName của thông tin lớp và nhóm của sinh viên. */
    public String getClassName() { return className; }
    /** Gán giá trị cho thuộc tính ClassName của DTO lớp và nhóm của sinh viên. */
    public void setClassName(String className) { this.className = className; }
    /** Lấy giá trị thuộc tính GroupName của thông tin lớp và nhóm của sinh viên. */
    public String getGroupName() { return groupName; }
    /** Gán giá trị cho thuộc tính GroupName của DTO lớp và nhóm của sinh viên. */
    public void setGroupName(String groupName) { this.groupName = groupName; }
}
