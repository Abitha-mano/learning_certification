package com.company.learning.service.impl;

import com.company.learning.dto.request.AssessmentRequest;
import com.company.learning.dto.request.AssessmentSubmitRequest;
import com.company.learning.dto.response.AssessmentResponse;
import com.company.learning.dto.response.AssessmentSubmitResponse;
import com.company.learning.entity.Assessment;
import com.company.learning.entity.AssessmentSubmission;
import com.company.learning.entity.Certification;
import com.company.learning.entity.Course;
import com.company.learning.entity.Employee;
import com.company.learning.entity.Enrollment;
import com.company.learning.entity.EnrollmentStatus;
import com.company.learning.exception.BadRequestException;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.AssessmentRepository;
import com.company.learning.repository.AssessmentSubmissionRepository;
import com.company.learning.repository.CertificationRepository;
import com.company.learning.repository.CourseRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.EnrollmentRepository;
import com.company.learning.service.AssessmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssessmentSubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final EmployeeRepository employeeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificationRepository certificationRepository;

    public AssessmentServiceImpl(AssessmentRepository assessmentRepository,
                                  AssessmentSubmissionRepository submissionRepository,
                                  CourseRepository courseRepository,
                                  EmployeeRepository employeeRepository,
                                  EnrollmentRepository enrollmentRepository,
                                  CertificationRepository certificationRepository) {
        this.assessmentRepository = assessmentRepository;
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
        this.employeeRepository = employeeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.certificationRepository = certificationRepository;
    }

    @Override
    @Transactional
    public AssessmentResponse createAssessment(AssessmentRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + request.getCourseId()));

        if (request.getPassingMarks() > request.getTotalMarks()) {
            throw new BadRequestException("Passing marks cannot exceed total marks");
        }

        Assessment assessment = new Assessment(course, request.getTitle(), request.getTotalMarks(), request.getPassingMarks());
        assessment = assessmentRepository.save(assessment);
        return toResponse(assessment);
    }

    @Override
    @Transactional
    public AssessmentSubmitResponse submit(Long assessmentId, AssessmentSubmitRequest request, String authenticatedUsername) {
        Assessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found with id: " + assessmentId));

        Employee employee = employeeRepository.findByUserUsername(authenticatedUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for the authenticated user"));

        if (request.getScoreObtained() > assessment.getTotalMarks()) {
            throw new BadRequestException("Score obtained cannot exceed total marks of " + assessment.getTotalMarks());
        }

        Enrollment enrollment = enrollmentRepository
                .findByEmployeeIdAndCourseId(employee.getId(), assessment.getCourse().getId())
                .orElseThrow(() -> new BadRequestException(
                        "Employee must be enrolled in the course before submitting an assessment for it"));

        boolean passed = request.getScoreObtained() >= assessment.getPassingMarks();

        AssessmentSubmission submission = new AssessmentSubmission(assessment, employee, request.getScoreObtained(), passed);
        submission = submissionRepository.save(submission);

        String certificateCode = null;

        if (passed) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setProgressPercentage(100);
            enrollment.setCompletedAt(LocalDateTime.now());
            enrollmentRepository.save(enrollment);

            Certification certification = certificationRepository
                    .findByEmployeeIdAndCourseId(employee.getId(), assessment.getCourse().getId())
                    .orElse(null);

            if (certification == null) {
                certificateCode = generateCertificateCode(employee.getId(), assessment.getCourse().getId());
                certification = new Certification(employee, assessment.getCourse(), certificateCode);
                certificationRepository.save(certification);
            } else {
                certificateCode = certification.getCertificateCode();
            }
        } else {
            enrollment.setStatus(EnrollmentStatus.IN_PROGRESS);
            if (enrollment.getProgressPercentage() < 50) {
                enrollment.setProgressPercentage(50);
            }
            enrollmentRepository.save(enrollment);
        }

        return new AssessmentSubmitResponse(
                submission.getId(),
                assessment.getId(),
                employee.getId(),
                submission.getScoreObtained(),
                assessment.getTotalMarks(),
                passed,
                submission.getSubmittedAt(),
                certificateCode
        );
    }

    private String generateCertificateCode(Long employeeId, Long courseId) {
        return "CERT-" + employeeId + "-" + courseId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private AssessmentResponse toResponse(Assessment assessment) {
        return new AssessmentResponse(
                assessment.getId(),
                assessment.getCourse().getId(),
                assessment.getCourse().getTitle(),
                assessment.getTitle(),
                assessment.getTotalMarks(),
                assessment.getPassingMarks()
        );
    }
}
