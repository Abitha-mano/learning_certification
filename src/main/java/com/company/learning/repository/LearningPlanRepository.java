package com.company.learning.repository;

import com.company.learning.entity.LearningPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningPlanRepository extends JpaRepository<LearningPlan, Long> {
    List<LearningPlan> findByEmployeeId(Long employeeId);
}
