package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table ASSIGNMENTTEMPLATE. */
public class AssignmentTemplate {
    private Integer templateId;
    private Integer subjectExpertId;
    private String templateName;
    private String description;
    private String rubric;
    private String status;

    public AssignmentTemplate() {}

    public Integer getTemplateId() { return templateId; }
    public void setTemplateId(Integer templateId) { this.templateId = templateId; }
    public Integer getSubjectExpertId() { return subjectExpertId; }
    public void setSubjectExpertId(Integer subjectExpertId) { this.subjectExpertId = subjectExpertId; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRubric() { return rubric; }
    public void setRubric(String rubric) { this.rubric = rubric; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
