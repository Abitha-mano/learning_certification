package com.company.learning.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AssessmentSubmitRequest {

    @NotNull(message = "Score obtained is required")
    @Min(value = 0, message = "Score cannot be negative")
    private Integer scoreObtained;

    public Integer getScoreObtained() {
        return scoreObtained;
    }

    public void setScoreObtained(Integer scoreObtained) {
        this.scoreObtained = scoreObtained;
    }
}
