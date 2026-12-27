package com.wipro.talentnext.marksservice.kafka;

import com.wipro.talentnext.marksservice.event.StudentRegisteredEvent;
import com.wipro.talentnext.marksservice.model.ReceivedStudentEvent;
import com.wipro.talentnext.marksservice.repository.ReceivedStudentEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Consumes student registration events from the student-events
 * topic. Each event is displayed in the log and stored, so it can
 * also be checked through GET /marks/events/received.
 */
@Service
public class StudentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StudentEventConsumer.class);

    private final ReceivedStudentEventRepository receivedEventRepository;

    public StudentEventConsumer(ReceivedStudentEventRepository receivedEventRepository) {
        this.receivedEventRepository = receivedEventRepository;
    }

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void consume(StudentRegisteredEvent event) {
        handle(event);
    }

    public void handle(StudentRegisteredEvent event) {
        log.info("Received student registration event: studentId={}, studentName={}, "
                        + "email={}, department={}, registeredAt={}",
                event.studentId(), event.studentName(), event.email(),
                event.department(), event.registeredAt());

        // Kafka delivers at least once. If this event was already
        // stored, skip it instead of creating a duplicate record.
        if (receivedEventRepository.existsByStudentId(event.studentId())) {
            log.info("Student registration event for student {} already stored, skipping",
                    event.studentId());
            return;
        }
        receivedEventRepository.save(new ReceivedStudentEvent(
                event.studentId(), event.studentName(), event.email(),
                event.department(), event.registeredAt(), Instant.now()));
    }
}
