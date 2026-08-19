package com.company.learning.service;

import com.company.learning.dto.request.AssessmentSubmitRequest;
import com.company.learning.dto.response.AssessmentSubmitResponse;
import com.company.learning.entity.Assessment;
import com.company.learning.entity.AssessmentSubmission;
import com.company.learning.entity.Course;
import com.company.learning.entity.Employee;
import com.company.learning.entity.Enrollment;
import com.company.learning.exception.BadRequestException;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.AssessmentRepository;
import com.company.learning.repository.AssessmentSubmissionRepository;
import com.company.learning.repository.CertificationRepository;
import com.company.learning.repository.CourseRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.EnrollmentRepository;
import com.company.learning.service.impl.AssessmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private AssessmentSubmissionRepository submissionRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CertificationRepository certificationRepository;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    private Course course;
    private Employee employee;
    private Assessment assessment;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        course = new Course("Spring Boot Basics", "desc", 8, "Technical");
        course.setId(1L);

        employee = new Employee("Jane Doe", "jane@company.com", "Engineering", null);
        employee.setId(1L);

        assessment = new Assessment(course, "Final Quiz", 100, 60);
        assessment.setId(10L);

        enrollment = new Enrollment(employee, course);
    }

    @Test
    void submit_whenScorePasses_issuesCertification() {
        AssessmentSubmitRequest request = new AssessmentSubmitRequest();
        request.setScoreObtained(75);

        when(assessmentRepository.findById(10L)).thenReturn(Optional.of(assessment));
        when(employeeRepository.findByUserUsername("jane")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.findByEmployeeIdAndCourseId(1L, 1L)).thenReturn(Optional.of(enrollment));

        AssessmentSubmission savedSubmission = new AssessmentSubmission(assessment, employee, 75, true);
        savedSubmission.setId(500L);
        when(submissionRepository.save(any(AssessmentSubmission.class))).thenReturn(savedSubmission);
        when(certificationRepository.findByEmployeeIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());

        AssessmentSubmitResponse response = assessmentService.submit(10L, request, "jane");

        assertEquals(true, response.isPassed());
        assertNotNull(response.getCertificateCode());
        assertEquals("COMPLETED", enrollment.getStatus().name());
        assertEquals(100, enrollment.getProgressPercentage());
    }

    @Test
    void submit_whenScoreFails_noCertificationIssued() {
        AssessmentSubmitRequest request = new AssessmentSubmitRequest();
        request.setScoreObtained(40);

        when(assessmentRepository.findById(10L)).thenReturn(Optional.of(assessment));
        when(employeeRepository.findByUserUsername("jane")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.findByEmployeeIdAndCourseId(1L, 1L)).thenReturn(Optional.of(enrollment));

        AssessmentSubmission savedSubmission = new AssessmentSubmission(assessment, employee, 40, false);
        savedSubmission.setId(501L);
        when(submissionRepository.save(any(AssessmentSubmission.class))).thenReturn(savedSubmission);

        AssessmentSubmitResponse response = assessmentService.submit(10L, request, "jane");

        assertEquals(false, response.isPassed());
        assertNull(response.getCertificateCode());
        assertEquals("IN_PROGRESS", enrollment.getStatus().name());
    }

    @Test
    void submit_whenNotEnrolled_throwsBadRequestException() {
        AssessmentSubmitRequest request = new AssessmentSubmitRequest();
        request.setScoreObtained(75);

        when(assessmentRepository.findById(10L)).thenReturn(Optional.of(assessment));
        when(employeeRepository.findByUserUsername("jane")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.findByEmployeeIdAndCourseId(1L, 1L)).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> assessmentService.submit(10L, request, "jane"));
    }

    @Test
    void submit_whenAssessmentMissing_throwsResourceNotFoundException() {
        when(assessmentRepository.findById(999L)).thenReturn(Optional.empty());

        AssessmentSubmitRequest request = new AssessmentSubmitRequest();
        request.setScoreObtained(50);

        assertThrows(ResourceNotFoundException.class, () -> assessmentService.submit(999L, request, "jane"));
    }
}
