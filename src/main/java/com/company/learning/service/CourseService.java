package com.company.learning.service;

import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.response.CourseResponse;

import java.util.List;

public interface CourseService {
    CourseResponse createCourse(CourseRequest request);
    List<CourseResponse> getAllCourses();
    CourseResponse getCourseById(Long id);
}
