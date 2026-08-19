package com.company.learning.dto.response;

import java.time.LocalDate;
import java.util.List;

public class LearningPlanResponse {

    private Long id;
    private Long employeeId;
    private String title;
    private LocalDate targetCompletionDate;
    private List<CourseResponse> plannedCourses;

    public LearningPlanResponse() {
    }

    public LearningPlanResponse(Long id, Long employeeId, String title, LocalDate targetCompletionDate,
                                 List<CourseResponse> plannedCourses) {
        this.id = id;
        this.employeeId = employeeId;
        this.title = title;
        this.targetCompletionDate = targetCompletionDate;
        this.plannedCourses = plannedCourses;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getTargetCompletionDate() {
        return targetCompletionDate;
    }

    public void setTargetCompletionDate(LocalDate targetCompletionDate) {
        this.targetCompletionDate = targetCompletionDate;
    }

    public List<CourseResponse> getPlannedCourses() {
        return plannedCourses;
    }

    public void setPlannedCourses(List<CourseResponse> plannedCourses) {
        this.plannedCourses = plannedCourses;
    }
}
