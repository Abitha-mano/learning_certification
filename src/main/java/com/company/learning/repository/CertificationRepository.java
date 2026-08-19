package com.company.learning.repository;

import com.company.learning.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByEmployeeId(Long employeeId);
    Optional<Certification> findByEmployeeIdAndCourseId(Long employeeId, Long courseId);
    boolean existsByEmployeeIdAndCourseId(Long employeeId, Long courseId);
}
