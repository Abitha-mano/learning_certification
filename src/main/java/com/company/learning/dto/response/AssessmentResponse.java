package com.company.learning.dto.response;

public class AssessmentResponse {

    private Long id;
    private Long courseId;
    private String courseTitle;
    private String title;
    private Integer totalMarks;
    private Integer passingMarks;

    public AssessmentResponse() {
    }

    public AssessmentResponse(Long id, Long courseId, String courseTitle, String title,
                               Integer totalMarks, Integer passingMarks) {
        this.id = id;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.title = title;
        this.totalMarks = totalMarks;
        this.passingMarks = passingMarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Integer getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(Integer passingMarks) {
        this.passingMarks = passingMarks;
    }
}
