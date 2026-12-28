package com.wipro.talentnext.courseservice;

import com.wipro.talentnext.courseservice.controller.CourseController;
import com.wipro.talentnext.courseservice.exception.CourseNotFoundException;
import com.wipro.talentnext.courseservice.model.Course;
import com.wipro.talentnext.courseservice.service.CourseService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** MockMvc tests for the course-service endpoints. */
@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    private Course springBoot() {
        Course course = new Course("Spring Boot", 4);
        course.setCourseId(2L);
        return course;
    }

    @Test
    @DisplayName("GET /courses returns 200 with the course list")
    void getAllCoursesReturns200() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(springBoot()));

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Spring Boot"));
    }

    @Test
    @DisplayName("GET /courses/{id} returns 200 for an existing course")
    void getCourseByIdReturns200() throws Exception {
        when(courseService.getCourseById(2L)).thenReturn(springBoot());

        mockMvc.perform(get("/courses/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credits").value(4));
    }

    @Test
    @DisplayName("GET /courses/{id} returns 404 for a missing course")
    void getCourseByIdReturns404() throws Exception {
        when(courseService.getCourseById(9999L))
                .thenThrow(new CourseNotFoundException(9999L));

        mockMvc.perform(get("/courses/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found with id: 9999"));
    }

    @Test
    @DisplayName("POST /courses returns 201 for a new course")
    void createCourseReturns201() throws Exception {
        when(courseService.createCourse(any(Course.class))).thenReturn(springBoot());

        mockMvc.perform(post("/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseName\":\"Spring Boot\",\"credits\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId").value(2));
    }
}
