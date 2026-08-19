package com.company.learning.repository;

import com.company.learning.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByEmployeeId(Long employeeId);

    Optional<Enrollment> findByEmployeeIdAndCourseId(Long employeeId, Long courseId);

    boolean existsByEmployeeIdAndCourseId(Long employeeId, Long courseId);
}
