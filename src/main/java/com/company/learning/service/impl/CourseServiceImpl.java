package com.company.learning.service.impl;

import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.response.CourseResponse;
import com.company.learning.entity.Course;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CourseRepository;
import com.company.learning.service.CourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        Course course = new Course(request.getTitle(), request.getDescription(),
                request.getDurationHours(), request.getCategory());
        course = courseRepository.save(course);
        return toResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        return toResponse(course);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getDurationHours(),
                course.getCategory(),
                course.isActive(),
                course.getCreatedAt()
        );
    }
}
