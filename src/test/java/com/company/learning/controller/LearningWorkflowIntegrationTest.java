package com.company.learning.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.company.learning.dto.request.AssessmentRequest;
import com.company.learning.dto.request.AssessmentSubmitRequest;
import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.request.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the full end-to-end business workflow:
 * register (admin) -> create course -> create assessment ->
 * register (employee) -> enroll -> submit passing assessment -> certification issued.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LearningWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullLearningLifecycle_enrollAssessCertify() throws Exception {
        // 1. Register an admin and create a course
        String adminToken = registerAndGetToken("admin1", "admin1@company.com", "Admin One", "ADMIN");

        CourseRequest course = new CourseRequest();
        course.setTitle("Cloud Fundamentals");
        course.setDescription("Intro to cloud computing");
        course.setDurationHours(6);
        course.setCategory("Technical");

        String courseResponse = mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long courseId = objectMapper.readTree(courseResponse).get("id").asLong();

        // 2. Admin creates an assessment for the course
        AssessmentRequest assessmentRequest = new AssessmentRequest();
        assessmentRequest.setCourseId(courseId);
        assessmentRequest.setTitle("Cloud Basics Quiz");
        assessmentRequest.setTotalMarks(100);
        assessmentRequest.setPassingMarks(60);

        String assessmentResponse = mockMvc.perform(post("/api/assessments")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(assessmentRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long assessmentId = objectMapper.readTree(assessmentResponse).get("id").asLong();

        // 3. Register an employee
        String employeeToken = registerAndGetToken("emp1", "emp1@company.com", "Employee One", "EMPLOYEE");

        String employeeMe = registerResponseCache;
        Long employeeId = objectMapper.readTree(employeeMe).get("employeeId").asLong();

        // 4. Employee enrolls in the course
        mockMvc.perform(post("/api/courses/" + courseId + "/enroll")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"));

        // 5. Employee submits the assessment with a passing score
        AssessmentSubmitRequest submitRequest = new AssessmentSubmitRequest();
        submitRequest.setScoreObtained(80);

        mockMvc.perform(post("/api/assessments/" + assessmentId + "/submit")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(submitRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.certificateCode").exists());

        // 6. Verify certification appears for the employee
        String certResponse = mockMvc.perform(get("/api/employees/" + employeeId + "/certifications")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode certs = objectMapper.readTree(certResponse);
        assertTrue(certs.isArray() && certs.size() == 1);
        assertTrue(certs.get(0).get("certificateCode").asText().startsWith("CERT-"));

        // 7. Verify the employee's course progress shows COMPLETED
        mockMvc.perform(get("/api/employees/" + employeeId + "/courses")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].enrollmentStatus").value("COMPLETED"))
                .andExpect(jsonPath("$[0].progressPercentage").value(100));
    }

    private String registerResponseCache;

    private String registerAndGetToken(String username, String email, String fullName, String role) throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setPassword("Secret123");
        request.setFullName(fullName);
        request.setDepartment("General");
        request.setRole(role);

        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        registerResponseCache = response;
        return objectMapper.readTree(response).get("token").asText();
    }
}
