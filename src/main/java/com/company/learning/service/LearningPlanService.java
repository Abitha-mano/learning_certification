package com.company.learning.service;

import com.company.learning.dto.request.LearningPlanRequest;
import com.company.learning.dto.response.LearningPlanResponse;

import java.util.List;

public interface LearningPlanService {
    LearningPlanResponse createPlan(LearningPlanRequest request, String authenticatedUsername);
    List<LearningPlanResponse> getPlansForEmployee(Long employeeId);
}
