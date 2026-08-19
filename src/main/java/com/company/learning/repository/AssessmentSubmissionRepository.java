package com.company.learning.repository;

import com.company.learning.entity.AssessmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentSubmissionRepository extends JpaRepository<AssessmentSubmission, Long> {
    List<AssessmentSubmission> findByEmployeeId(Long employeeId);
}
