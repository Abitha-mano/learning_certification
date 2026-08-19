package com.company.learning.controller;

import com.company.learning.dto.request.AssessmentRequest;
import com.company.learning.dto.request.AssessmentSubmitRequest;
import com.company.learning.dto.response.AssessmentResponse;
import com.company.learning.dto.response.AssessmentSubmitResponse;
import com.company.learning.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assessments")
@Tag(name = "Assessments", description = "Create assessments and submit results")
@SecurityRequirement(name = "bearerAuth")
public class AssessmentController {

    private final AssessmentService assessmentService;

    public AssessmentController(AssessmentService assessmentService) {
        this.assessmentService = assessmentService;
    }

    @PostMapping
    @Operation(summary = "Create an assessment for a course (ADMIN only)")
    public ResponseEntity<AssessmentResponse> createAssessment(@Valid @RequestBody AssessmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assessmentService.createAssessment(request));
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit an assessment result for the authenticated employee; issues a certification on pass")
    public ResponseEntity<AssessmentSubmitResponse> submit(@PathVariable("id") Long assessmentId,
                                                             @Valid @RequestBody AssessmentSubmitRequest request,
                                                             Authentication authentication) {
        AssessmentSubmitResponse response = assessmentService.submit(assessmentId, request, authentication.getName());
        return ResponseEntity.ok(response);
    }
}
