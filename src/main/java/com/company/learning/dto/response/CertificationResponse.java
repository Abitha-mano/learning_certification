package com.company.learning.dto.response;

import java.time.LocalDateTime;

public class CertificationResponse {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private Long courseId;
    private String courseTitle;
    private String certificateCode;
    private LocalDateTime issuedAt;

    public CertificationResponse() {
    }

    public CertificationResponse(Long id, Long employeeId, String employeeName, Long courseId,
                                  String courseTitle, String certificateCode, LocalDateTime issuedAt) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.certificateCode = certificateCode;
        this.issuedAt = issuedAt;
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

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }
}
