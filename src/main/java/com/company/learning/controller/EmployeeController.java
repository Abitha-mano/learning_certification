package com.company.learning.controller;

import com.company.learning.dto.request.LearningPlanRequest;
import com.company.learning.dto.response.CertificationResponse;
import com.company.learning.dto.response.EmployeeCourseResponse;
import com.company.learning.dto.response.LearningPlanResponse;
import com.company.learning.service.CertificationService;
import com.company.learning.service.EnrollmentService;
import com.company.learning.service.LearningPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees", description = "Employee learning progress, certifications and learning plans")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EnrollmentService enrollmentService;
    private final CertificationService certificationService;
    private final LearningPlanService learningPlanService;

    public EmployeeController(EnrollmentService enrollmentService,
                               CertificationService certificationService,
                               LearningPlanService learningPlanService) {
        this.enrollmentService = enrollmentService;
        this.certificationService = certificationService;
        this.learningPlanService = learningPlanService;
    }

    @GetMapping("/{id}/courses")
    @Operation(summary = "Track learning progress: list courses an employee is enrolled in, with status/progress")
    public ResponseEntity<List<EmployeeCourseResponse>> getEmployeeCourses(@PathVariable("id") Long employeeId) {
        return ResponseEntity.ok(enrollmentService.getCoursesForEmployee(employeeId));
    }

    @GetMapping("/{id}/certifications")
    @Operation(summary = "List certifications issued to an employee")
    public ResponseEntity<List<CertificationResponse>> getEmployeeCertifications(@PathVariable("id") Long employeeId) {
        return ResponseEntity.ok(certificationService.getCertificationsForEmployee(employeeId));
    }

    @PostMapping("/me/learning-plans")
    @Operation(summary = "Create a learning plan for the authenticated employee")
    public ResponseEntity<LearningPlanResponse> createLearningPlan(@Valid @RequestBody LearningPlanRequest request,
                                                                     Authentication authentication) {
        LearningPlanResponse response = learningPlanService.createPlan(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/learning-plans")
    @Operation(summary = "List learning plans for an employee")
    public ResponseEntity<List<LearningPlanResponse>> getLearningPlans(@PathVariable("id") Long employeeId) {
        return ResponseEntity.ok(learningPlanService.getPlansForEmployee(employeeId));
    }
}
