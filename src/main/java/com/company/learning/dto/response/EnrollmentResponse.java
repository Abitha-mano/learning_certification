package com.company.learning.dto.response;

import java.time.LocalDateTime;

public class EnrollmentResponse {

    private Long enrollmentId;
    private Long employeeId;
    private String employeeName;
    private Long courseId;
    private String courseTitle;
    private String status;
    private Integer progressPercentage;
    private LocalDateTime enrolledAt;
    private LocalDateTime completedAt;

    public EnrollmentResponse() {
    }

    public EnrollmentResponse(Long enrollmentId, Long employeeId, String employeeName, Long courseId,
                               String courseTitle, String status, Integer progressPercentage,
                               LocalDateTime enrolledAt, LocalDateTime completedAt) {
        this.enrollmentId = enrollmentId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.status = status;
        this.progressPercentage = progressPercentage;
        this.enrolledAt = enrolledAt;
        this.completedAt = completedAt;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(LocalDateTime enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
