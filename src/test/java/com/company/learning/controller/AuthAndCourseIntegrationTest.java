package com.company.learning.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.request.LoginRequest;
import com.company.learning.dto.request.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndCourseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_thenLogin_thenAccessProtectedEndpointWithToken() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("john.doe");
        register.setEmail("john.doe@company.com");
        register.setPassword("Secret123");
        register.setFullName("John Doe");
        register.setDepartment("Engineering");
        register.setRole("ADMIN");

        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        String token = json.get("token").asText();

        // Create a course using the token (ADMIN role required)
        CourseRequest course = new CourseRequest();
        course.setTitle("Spring Boot Basics");
        course.setDescription("Learn the fundamentals of Spring Boot");
        course.setDurationHours(10);
        course.setCategory("Technical");

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(course)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spring Boot Basics"));

        // List courses (any authenticated user)
        mockMvc.perform(get("/api/courses").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Spring Boot Basics"));
    }

    @Test
    void accessProtectedEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_withDuplicateUsername_returns409() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("dup.user");
        register.setEmail("dup1@company.com");
        register.setPassword("Secret123");
        register.setFullName("Dup User");

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());

        register.setEmail("dup2@company.com");
        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void login_withInvalidCredentials_returns401() throws Exception {
        LoginRequest login = new LoginRequest();
        login.setUsername("nonexistent");
        login.setPassword("wrongpass");

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createCourse_withValidationErrors_returns400() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("admin.user");
        register.setEmail("admin.user@company.com");
        register.setPassword("Secret123");
        register.setFullName("Admin User");
        register.setRole("ADMIN");

        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(response).get("token").asText();

        // Missing required fields (title, durationHours, category)
        mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
