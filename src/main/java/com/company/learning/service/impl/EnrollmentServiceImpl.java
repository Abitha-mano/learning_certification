package com.company.learning.service.impl;

import com.company.learning.dto.request.EnrollRequest;
import com.company.learning.dto.response.EmployeeCourseResponse;
import com.company.learning.dto.response.EnrollmentResponse;
import com.company.learning.entity.Course;
import com.company.learning.entity.Employee;
import com.company.learning.entity.Enrollment;
import com.company.learning.exception.ConflictException;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CourseRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.EnrollmentRepository;
import com.company.learning.service.EnrollmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                  EmployeeRepository employeeRepository,
                                  CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public EnrollmentResponse enroll(Long courseId, EnrollRequest request, String authenticatedUsername) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Employee employee;
        if (request != null && request.getEmployeeId() != null) {
            employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + request.getEmployeeId()));
        } else {
            employee = employeeRepository.findByUserUsername(authenticatedUsername)
                    .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for the authenticated user"));
        }

        if (enrollmentRepository.existsByEmployeeIdAndCourseId(employee.getId(), courseId)) {
            throw new ConflictException("Employee is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment(employee, course);
        enrollment = enrollmentRepository.save(enrollment);

        return toResponse(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeCourseResponse> getCoursesForEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }
        return enrollmentRepository.findByEmployeeId(employeeId).stream()
                .map(e -> new EmployeeCourseResponse(
                        e.getCourse().getId(),
                        e.getCourse().getTitle(),
                        e.getCourse().getCategory(),
                        e.getCourse().getDurationHours(),
                        e.getStatus().name(),
                        e.getProgressPercentage()
                ))
                .collect(Collectors.toList());
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getEmployee().getId(),
                enrollment.getEmployee().getFullName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getStatus().name(),
                enrollment.getProgressPercentage(),
                enrollment.getEnrolledAt(),
                enrollment.getCompletedAt()
        );
    }
}
