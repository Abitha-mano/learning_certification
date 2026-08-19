package com.company.learning.service;

import com.company.learning.dto.request.AssessmentRequest;
import com.company.learning.dto.request.AssessmentSubmitRequest;
import com.company.learning.dto.response.AssessmentResponse;
import com.company.learning.dto.response.AssessmentSubmitResponse;

public interface AssessmentService {
    AssessmentResponse createAssessment(AssessmentRequest request);
    AssessmentSubmitResponse submit(Long assessmentId, AssessmentSubmitRequest request, String authenticatedUsername);
}
