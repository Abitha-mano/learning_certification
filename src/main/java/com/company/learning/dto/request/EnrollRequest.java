package com.company.learning.dto.request;

public class EnrollRequest {

    /**
     * Optional. Admins may enroll a specific employee by id.
     * If omitted, the currently authenticated employee is enrolled.
     */
    private Long employeeId;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}
