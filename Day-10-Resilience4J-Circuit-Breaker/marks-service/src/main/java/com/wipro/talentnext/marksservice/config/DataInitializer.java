package com.wipro.talentnext.marksservice.config;

import com.wipro.talentnext.marksservice.model.Marks;
import com.wipro.talentnext.marksservice.repository.MarksRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MarksRepository marksRepository;

    public DataInitializer(MarksRepository marksRepository) {
        this.marksRepository = marksRepository;
    }

    @Override
    public void run(String... args) {
        if (marksRepository.count() == 0) {
            marksRepository.save(new Marks(1L, "Java Programming", 92.5, 100.0));
            marksRepository.save(new Marks(1L, "Spring Boot", 90.0, 100.0));
            marksRepository.save(new Marks(2L, "Java Programming", 88.0, 100.0));
        }
    }
}
