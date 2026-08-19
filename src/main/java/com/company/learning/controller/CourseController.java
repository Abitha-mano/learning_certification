package com.company.learning.controller;

import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.request.EnrollRequest;
import com.company.learning.dto.response.CourseResponse;
import com.company.learning.dto.response.EnrollmentResponse;
import com.company.learning.service.CourseService;
import com.company.learning.service.EnrollmentService;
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
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Create/list courses and enroll employees")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public CourseController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    @Operation(summary = "Create a new course (ADMIN only)")
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(request));
    }

    @GetMapping
    @Operation(summary = "List all courses")
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a course by id")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PostMapping("/{id}/enroll")
    @Operation(summary = "Enroll the authenticated employee (or a specified employee, ADMIN only) into a course")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable("id") Long courseId,
                                                       @RequestBody(required = false) EnrollRequest request,
                                                       Authentication authentication) {
        EnrollmentResponse response = enrollmentService.enroll(courseId, request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
