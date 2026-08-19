package com.company.learning.dto.response;

public class EmployeeCourseResponse {

    private Long courseId;
    private String courseTitle;
    private String category;
    private Integer durationHours;
    private String enrollmentStatus;
    private Integer progressPercentage;

    public EmployeeCourseResponse() {
    }

    public EmployeeCourseResponse(Long courseId, String courseTitle, String category, Integer durationHours,
                                   String enrollmentStatus, Integer progressPercentage) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.category = category;
        this.durationHours = durationHours;
        this.enrollmentStatus = enrollmentStatus;
        this.progressPercentage = progressPercentage;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Integer durationHours) {
        this.durationHours = durationHours;
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }

    public void setEnrollmentStatus(String enrollmentStatus) {
        this.enrollmentStatus = enrollmentStatus;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
}
