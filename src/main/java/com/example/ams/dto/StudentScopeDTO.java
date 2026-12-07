package com.example.ams.dto;

import java.time.LocalDateTime;

/** Mang thông tin assignment scope và bài tập mà sinh viên đang tham gia được phép xem. */
public class StudentScopeDTO {

    private String references;
    private String criteria;

    /** HuyLQ update: Doc va gan tai lieu tham khao cua scope */
    public String getReferences() {
        return references;
    }

    public void setReferences(String value) {
        references = value;
    }

    /** HuyLQ update: Doc va gan tieu chi danh gia cua scope */
    public String getCriteria() {
        return criteria;
    }

    public void setCriteria(String value) {
        criteria = value;
    }

    private int assignmentId;

    /** HuyLQ update: Lien ket scope voi assignment de dieu huong doc lap voi task */
    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int value) {
        assignmentId = value;
    }

    private int scopeId;
    private String title;
    private String description;
    private String className;
    private String scopeType;
    private String groupName;
    private String status;
    private LocalDateTime dueDate;
    private int taskCount;
    private int completedTaskCount;
    private int classId;
    private int subjectId;
    private String subjectCode;

    /** HuyLQ update: Thong tin lop mon cua de bai */
    public int getClassId() {
        return classId;
    }

    public void setClassId(int value) {
        classId = value;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int value) {
        subjectId = value;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String value) {
        subjectCode = value;
    }

    /** Lấy giá trị thuộc tính ScopeId của scope sinh viên. */
    public int getScopeId() {
        return scopeId;
    }

    /** Gán giá trị cho thuộc tính ScopeId của DTO scope sinh viên. */
    public void setScopeId(int scopeId) {
        this.scopeId = scopeId;
    }

    /** Lấy giá trị thuộc tính Title của scope sinh viên. */
    public String getTitle() {
        return title;
    }

    /** Gán giá trị cho thuộc tính Title của DTO scope sinh viên. */
    public void setTitle(String title) {
        this.title = title;
    }

    /** Lấy giá trị thuộc tính Description của scope sinh viên. */
    public String getDescription() {
        return description;
    }

    /** Gán giá trị cho thuộc tính Description của DTO scope sinh viên. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Lấy giá trị thuộc tính ClassName của scope sinh viên. */
    public String getClassName() {
        return className;
    }

    /** Gán giá trị cho thuộc tính ClassName của DTO scope sinh viên. */
    public void setClassName(String className) {
        this.className = className;
    }

    /** Lấy giá trị thuộc tính ScopeType của scope sinh viên. */
    public String getScopeType() {
        return scopeType;
    }

    /** Gán giá trị cho thuộc tính ScopeType của DTO scope sinh viên. */
    public void setScopeType(String scopeType) {
        this.scopeType = scopeType;
    }

    /** Lấy giá trị thuộc tính GroupName của scope sinh viên. */
    public String getGroupName() {
        return groupName;
    }

    /** Gán giá trị cho thuộc tính GroupName của DTO scope sinh viên. */
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    /** Lấy giá trị thuộc tính Status của scope sinh viên. */
    public String getStatus() {
        return status;
    }

    /** Gán giá trị cho thuộc tính Status của DTO scope sinh viên. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy giá trị thuộc tính DueDate của scope sinh viên. */
    public LocalDateTime getDueDate() {
        return dueDate;
    }

    /** Gán giá trị cho thuộc tính DueDate của DTO scope sinh viên. */
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    /** Lấy giá trị thuộc tính TaskCount của scope sinh viên. */
    public int getTaskCount() {
        return taskCount;
    }

    /** Gán giá trị cho thuộc tính TaskCount của DTO scope sinh viên. */
    public void setTaskCount(int taskCount) {
        this.taskCount = taskCount;
    }

    /** Lấy giá trị thuộc tính CompletedTaskCount của scope sinh viên. */
    public int getCompletedTaskCount() {
        return completedTaskCount;
    }

    /** Gán giá trị cho thuộc tính CompletedTaskCount của DTO scope sinh viên. */
    public void setCompletedTaskCount(int completedTaskCount) {
        this.completedTaskCount = completedTaskCount;
    }

    /** Lấy giá trị thuộc tính ProgressPercent của scope sinh viên. */
    public int getProgressPercent() {
        return taskCount == 0 ? 0 : (completedTaskCount * 100) / taskCount;
    }
}
