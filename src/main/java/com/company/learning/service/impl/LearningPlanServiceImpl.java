package com.company.learning.service.impl;

import com.company.learning.dto.request.LearningPlanRequest;
import com.company.learning.dto.response.CourseResponse;
import com.company.learning.dto.response.LearningPlanResponse;
import com.company.learning.entity.Course;
import com.company.learning.entity.Employee;
import com.company.learning.entity.LearningPlan;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CourseRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.LearningPlanRepository;
import com.company.learning.service.LearningPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LearningPlanServiceImpl implements LearningPlanService {

    private final LearningPlanRepository learningPlanRepository;
    private final EmployeeRepository employeeRepository;
    private final CourseRepository courseRepository;

    public LearningPlanServiceImpl(LearningPlanRepository learningPlanRepository,
                                    EmployeeRepository employeeRepository,
                                    CourseRepository courseRepository) {
        this.learningPlanRepository = learningPlanRepository;
        this.employeeRepository = employeeRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public LearningPlanResponse createPlan(LearningPlanRequest request, String authenticatedUsername) {
        Employee employee = employeeRepository.findByUserUsername(authenticatedUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for the authenticated user"));

        LearningPlan plan = new LearningPlan(employee, request.getTitle(), request.getTargetCompletionDate());

        if (request.getCourseIds() != null && !request.getCourseIds().isEmpty()) {
            Set<Course> courses = new HashSet<>(courseRepository.findAllById(request.getCourseIds()));
            plan.setPlannedCourses(courses);
        }

        plan = learningPlanRepository.save(plan);
        return toResponse(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LearningPlanResponse> getPlansForEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }
        return learningPlanRepository.findByEmployeeId(employeeId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private LearningPlanResponse toResponse(LearningPlan plan) {
        List<CourseResponse> courses = plan.getPlannedCourses().stream()
                .map(c -> new CourseResponse(c.getId(), c.getTitle(), c.getDescription(),
                        c.getDurationHours(), c.getCategory(), c.isActive(), c.getCreatedAt()))
                .collect(Collectors.toList());

        return new LearningPlanResponse(
                plan.getId(),
                plan.getEmployee().getId(),
                plan.getTitle(),
                plan.getTargetCompletionDate(),
                courses
        );
    }
}
