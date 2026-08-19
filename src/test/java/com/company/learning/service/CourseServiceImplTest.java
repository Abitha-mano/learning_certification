package com.company.learning.service;

import com.company.learning.dto.request.CourseRequest;
import com.company.learning.dto.response.CourseResponse;
import com.company.learning.entity.Course;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CourseRepository;
import com.company.learning.service.impl.CourseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceImplTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseServiceImpl courseService;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course("Java Fundamentals", "Intro to Java", 10, "Technical");
        course.setId(1L);
    }

    @Test
    void createCourse_savesAndReturnsCourse() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java Fundamentals");
        request.setDescription("Intro to Java");
        request.setDurationHours(10);
        request.setCategory("Technical");

        when(courseRepository.save(any(Course.class))).thenReturn(course);

        CourseResponse response = courseService.createCourse(request);

        assertEquals("Java Fundamentals", response.getTitle());
        assertEquals(10, response.getDurationHours());
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void getAllCourses_returnsListOfCourses() {
        when(courseRepository.findAll()).thenReturn(List.of(course));

        List<CourseResponse> result = courseService.getAllCourses();

        assertEquals(1, result.size());
        assertEquals("Java Fundamentals", result.get(0).getTitle());
    }

    @Test
    void getCourseById_whenFound_returnsCourse() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        CourseResponse response = courseService.getCourseById(1L);

        assertEquals(1L, response.getId());
    }

    @Test
    void getCourseById_whenNotFound_throwsResourceNotFoundException() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> courseService.getCourseById(99L));
    }
}
