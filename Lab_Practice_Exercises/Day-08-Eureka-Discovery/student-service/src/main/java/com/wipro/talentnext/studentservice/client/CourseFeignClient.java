package com.wipro.talentnext.studentservice.client;

import com.wipro.talentnext.studentservice.dto.CourseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative HTTP client for the course-service. The name is the
 * service id registered in Eureka; Spring Cloud LoadBalancer picks
 * a live instance from the registry for each call, so no URL is
 * configured here.
 */
@FeignClient(name = "course-service")
public interface CourseFeignClient {

    @GetMapping("/courses/{id}")
    CourseDto getCourseById(@PathVariable("id") Long courseId);
}
