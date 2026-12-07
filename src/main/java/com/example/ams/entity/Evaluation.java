//package com.example.ams.entity;
package com.example.ams.entity;

import com.example.ams.dto.CriterionScoreDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Maps one-to-one to the evaluation fields in SUBMISSIONS table. */
public class Evaluation {
    private Integer evaluationId;
    private Integer submissionId;
    private Integer teacherId;
    private BigDecimal score;
    private String feedback;
    private String result;
    private LocalDateTime evaluatedAt;
    private String criteriaScores;
    private List<CriterionScoreDTO> criteriaList;

    public Evaluation() {}

    public Integer getEvaluationId() { return evaluationId; }
    public void setEvaluationId(Integer evaluationId) { this.evaluationId = evaluationId; }
    public Integer getSubmissionId() { return submissionId; }
    public void setSubmissionId(Integer submissionId) { this.submissionId = submissionId; }
    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }
    public String getCriteriaScores() { return criteriaScores; }
    public void setCriteriaScores(String criteriaScores) { this.criteriaScores = criteriaScores; }
    public List<CriterionScoreDTO> getCriteriaList() { return criteriaList; }
    public void setCriteriaList(List<CriterionScoreDTO> criteriaList) { this.criteriaList = criteriaList; }
}
