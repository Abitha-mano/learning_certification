package com.company.learning.service;

import com.company.learning.dto.request.EnrollRequest;
import com.company.learning.dto.response.EnrollmentResponse;
import com.company.learning.entity.Course;
import com.company.learning.entity.Employee;
import com.company.learning.entity.Enrollment;
import com.company.learning.exception.ConflictException;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CourseRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.EnrollmentRepository;
import com.company.learning.service.impl.EnrollmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    private Course course;
    private Employee employee;

    @BeforeEach
    void setUp() {
        course = new Course("Spring Boot Basics", "Learn Spring Boot", 8, "Technical");
        course.setId(1L);

        employee = new Employee("Jane Doe", "jane@company.com", "Engineering", null);
        employee.setId(1L);
    }

    @Test
    void enroll_whenNotAlreadyEnrolled_createsEnrollment() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(employeeRepository.findByUserUsername("jane")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.existsByEmployeeIdAndCourseId(1L, 1L)).thenReturn(false);

        Enrollment saved = new Enrollment(employee, course);
        saved.setId(100L);
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(saved);

        EnrollmentResponse response = enrollmentService.enroll(1L, null, "jane");

        assertEquals("ENROLLED", response.getStatus());
        assertEquals(1L, response.getCourseId());
        assertEquals(1L, response.getEmployeeId());
    }

    @Test
    void enroll_whenCourseMissing_throwsResourceNotFoundException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> enrollmentService.enroll(99L, null, "jane"));
    }

    @Test
    void enroll_whenAlreadyEnrolled_throwsConflictException() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(employeeRepository.findByUserUsername("jane")).thenReturn(Optional.of(employee));
        when(enrollmentRepository.existsByEmployeeIdAndCourseId(1L, 1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> enrollmentService.enroll(1L, new EnrollRequest(), "jane"));
    }
}
