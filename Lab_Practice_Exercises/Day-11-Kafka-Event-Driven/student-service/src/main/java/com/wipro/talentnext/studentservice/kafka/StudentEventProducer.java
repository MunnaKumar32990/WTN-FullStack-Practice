package com.wipro.talentnext.studentservice.kafka;

import com.wipro.talentnext.studentservice.event.StudentRegisteredEvent;
import com.wipro.talentnext.studentservice.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

/**
 * Publishes student registration events to Kafka.
 *
 * Publishing is asynchronous and must not break registration: if the
 * broker is unavailable the failure is logged and the student stays
 * registered. In a production system an outbox table would be used
 * to guarantee the event is eventually published.
 */
@Service
public class StudentEventProducer {

    public static final String TOPIC = "student-events";

    private static final Logger log = LoggerFactory.getLogger(StudentEventProducer.class);

    private final KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;

    public StudentEventProducer(KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishStudentRegistered(Student student) {
        StudentRegisteredEvent event = new StudentRegisteredEvent(
                student.getStudentId(),
                student.getStudentName(),
                student.getEmail(),
                student.getDepartment(),
                Instant.now());
        // Publish on a background thread: even waiting for broker
        // metadata must not slow down the registration request.
        CompletableFuture.runAsync(() -> send(event));
    }

    private void send(StudentRegisteredEvent event) {
        try {
            // The student id is the message key, so all events for one
            // student land in the same partition and stay in order.
            kafkaTemplate.send(TOPIC, String.valueOf(event.studentId()), event)
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            log.warn("Could not publish student registration event "
                                    + "for student {}: {}", event.studentId(),
                                    failure.toString());
                        } else {
                            log.info("Published student registration event for student {} "
                                            + "to topic {} partition {} offset {}",
                                    event.studentId(), TOPIC,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            // Registration has already succeeded; a broker problem
            // should not turn it into a failed request.
            log.warn("Could not publish student registration event for student {}: {}",
                    event.studentId(), ex.toString());
        }
    }
}
