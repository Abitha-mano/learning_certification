package com.company.learning.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "learning_plans")
public class LearningPlan extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private String title;

    private LocalDate targetCompletionDate;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "learning_plan_courses",
            joinColumns = @JoinColumn(name = "learning_plan_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private Set<Course> plannedCourses = new HashSet<>();

    public LearningPlan() {
    }

    public LearningPlan(Employee employee, String title, LocalDate targetCompletionDate) {
        this.employee = employee;
        this.title = title;
        this.targetCompletionDate = targetCompletionDate;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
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

    public Set<Course> getPlannedCourses() {
        return plannedCourses;
    }

    public void setPlannedCourses(Set<Course> plannedCourses) {
        this.plannedCourses = plannedCourses;
    }
}
