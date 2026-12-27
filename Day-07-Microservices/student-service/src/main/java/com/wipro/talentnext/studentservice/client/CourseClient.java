package com.wipro.talentnext.studentservice.client;

import com.wipro.talentnext.studentservice.dto.CourseDto;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP client for the course-service. This is the inter-service
 * communication that replaces the in-process method call and the
 * database join the monolith used.
 */
@Component
public class CourseClient {

    private final RestTemplate restTemplate;
    private final String courseServiceBaseUrl;

    public CourseClient(RestTemplate restTemplate,
                        @Value("${course-service.base-url}") String courseServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.courseServiceBaseUrl = courseServiceBaseUrl;
    }

    /** GET {course-service}/courses/{id}; 404 becomes CourseNotFoundException. */
    public CourseDto getCourseById(Long courseId) {
        try {
            return restTemplate.getForObject(
                    courseServiceBaseUrl + "/courses/{id}", CourseDto.class, courseId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new CourseNotFoundException(courseId);
        }
    }
}
