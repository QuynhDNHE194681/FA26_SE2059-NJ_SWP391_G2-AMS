package com.example.ams.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CriterionScoreDTO {
    @JsonProperty("criterionId")
    private String criterionId;

    @JsonProperty("criterionName")
    private String criterionName;

    @JsonProperty("maxPoints")
    private double maxPoints;

    @JsonProperty("score")
    private double score;

    @JsonProperty("comment")
    private String comment;

    public CriterionScoreDTO() {}

    public CriterionScoreDTO(String criterionId, String criterionName, double maxPoints, double score, String comment) {
        this.criterionId = criterionId;
        this.criterionName = criterionName;
        this.maxPoints = maxPoints;
        this.score = score;
        this.comment = comment;
    }

    public String getCriterionId() { return criterionId; }
    public void setCriterionId(String criterionId) { this.criterionId = criterionId; }

    public String getCriterionName() { return criterionName; }
    public void setCriterionName(String criterionName) { this.criterionName = criterionName; }

    public double getMaxPoints() { return maxPoints; }
    public void setMaxPoints(double maxPoints) { this.maxPoints = maxPoints; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}

