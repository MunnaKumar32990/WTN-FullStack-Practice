package com.wipro.talentnext.studentservice.client;

import com.wipro.talentnext.studentservice.dto.CourseDto;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import feign.FeignException;
import org.springframework.stereotype.Component;

/**
 * Wraps the Feign client so a 404 from the course-service becomes
 * the domain exception the controller already handles.
 */
@Component
public class CourseClient {

    private final CourseFeignClient courseFeignClient;

    public CourseClient(CourseFeignClient courseFeignClient) {
        this.courseFeignClient = courseFeignClient;
    }

    /** GET course-service /courses/{id} via Eureka + LoadBalancer. */
    public CourseDto getCourseById(Long courseId) {
        try {
            return courseFeignClient.getCourseById(courseId);
        } catch (FeignException.NotFound ex) {
            throw new CourseNotFoundException(courseId);
        }
    }
}
