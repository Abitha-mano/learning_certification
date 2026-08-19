package com.company.learning.dto.response;

public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private Long employeeId;
    private String username;
    private String role;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long employeeId, String username, String role) {
        this.token = token;
        this.employeeId = employeeId;
        this.username = username;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
