package com.company.learning.dto.response;

import java.time.LocalDateTime;

public class AssessmentSubmitResponse {

    private Long submissionId;
    private Long assessmentId;
    private Long employeeId;
    private Integer scoreObtained;
    private Integer totalMarks;
    private boolean passed;
    private LocalDateTime submittedAt;
    private String certificateCode;

    public AssessmentSubmitResponse() {
    }

    public AssessmentSubmitResponse(Long submissionId, Long assessmentId, Long employeeId, Integer scoreObtained,
                                     Integer totalMarks, boolean passed, LocalDateTime submittedAt, String certificateCode) {
        this.submissionId = submissionId;
        this.assessmentId = assessmentId;
        this.employeeId = employeeId;
        this.scoreObtained = scoreObtained;
        this.totalMarks = totalMarks;
        this.passed = passed;
        this.submittedAt = submittedAt;
        this.certificateCode = certificateCode;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(Long assessmentId) {
        this.assessmentId = assessmentId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Integer getScoreObtained() {
        return scoreObtained;
    }

    public void setScoreObtained(Integer scoreObtained) {
        this.scoreObtained = scoreObtained;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }
}
