package com.wipro.talentnext.courseservice.config;

import com.wipro.talentnext.courseservice.model.Course;
import com.wipro.talentnext.courseservice.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Seeds sample courses on first startup. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;

    public DataInitializer(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() == 0) {
            courseRepository.saveAll(List.of(
                    new Course("Java Programming", 4),
                    new Course("Spring Boot", 4),
                    new Course("DBMS", 3)
            ));
        }
    }
}
