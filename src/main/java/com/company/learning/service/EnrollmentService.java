package com.company.learning.service;

import com.company.learning.dto.request.EnrollRequest;
import com.company.learning.dto.response.EmployeeCourseResponse;
import com.company.learning.dto.response.EnrollmentResponse;

import java.util.List;

public interface EnrollmentService {
    EnrollmentResponse enroll(Long courseId, EnrollRequest request, String authenticatedUsername);
    List<EmployeeCourseResponse> getCoursesForEmployee(Long employeeId);
}
