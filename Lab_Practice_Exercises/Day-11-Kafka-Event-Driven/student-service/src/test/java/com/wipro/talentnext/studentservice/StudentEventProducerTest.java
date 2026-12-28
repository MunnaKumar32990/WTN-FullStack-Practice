package com.wipro.talentnext.studentservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.talentnext.studentservice.event.StudentRegisteredEvent;
import com.wipro.talentnext.studentservice.kafka.StudentEventProducer;
import com.wipro.talentnext.studentservice.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Producer tests: KafkaTemplate is mocked, so the topic, key and
 * event payload are checked without a running broker.
 */
@ExtendWith(MockitoExtension.class)
class StudentEventProducerTest {

    @Mock
    private KafkaTemplate<String, StudentRegisteredEvent> kafkaTemplate;

    @Test
    @DisplayName("registration publishes a StudentRegisteredEvent to student-events")
    void publishesEventWithStudentIdAsKey() {
        when(kafkaTemplate.send(eq("student-events"), eq("7"),
                any(StudentRegisteredEvent.class)))
                .thenReturn(new CompletableFuture<SendResult<String, StudentRegisteredEvent>>());
        StudentEventProducer producer = new StudentEventProducer(kafkaTemplate);
        Student student = new Student("Priya Nair", "CSE", "priya@example.com", 95.0);
        student.setStudentId(7L);

        producer.publishStudentRegistered(student);

        ArgumentCaptor<StudentRegisteredEvent> captor =
                ArgumentCaptor.forClass(StudentRegisteredEvent.class);
        verify(kafkaTemplate, org.mockito.Mockito.timeout(2000))
                .send(eq("student-events"), eq("7"), captor.capture());
        StudentRegisteredEvent event = captor.getValue();
        assertThat(event.studentId()).isEqualTo(7L);
        assertThat(event.studentName()).isEqualTo("Priya Nair");
        assertThat(event.email()).isEqualTo("priya@example.com");
        assertThat(event.department()).isEqualTo("CSE");
        assertThat(event.registeredAt()).isNotNull();
    }

    @Test
    @DisplayName("a broker failure does not break registration")
    void brokerFailureIsLoggedNotThrown() {
        when(kafkaTemplate.send(any(String.class), any(String.class),
                any(StudentRegisteredEvent.class)))
                .thenThrow(new RuntimeException("broker unavailable"));
        StudentEventProducer producer = new StudentEventProducer(kafkaTemplate);
        Student student = new Student("Rahul Verma", "ECE", "rahul@example.com", 88.0);
        student.setStudentId(8L);

        assertThatCode(() -> producer.publishStudentRegistered(student))
                .doesNotThrowAnyException();
        verify(kafkaTemplate, org.mockito.Mockito.timeout(2000))
                .send(any(String.class), any(String.class),
                        any(StudentRegisteredEvent.class));
    }

    @Test
    @DisplayName("the event serializes to JSON with all registration fields")
    void eventSerializesToJson() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        StudentRegisteredEvent event = new StudentRegisteredEvent(
                7L, "Priya Nair", "priya@example.com", "CSE",
                Instant.parse("2026-12-27T10:15:30Z"));

        String json = mapper.writeValueAsString(event);

        assertThat(json).contains("\"studentId\":7")
                .contains("\"studentName\":\"Priya Nair\"")
                .contains("\"email\":\"priya@example.com\"")
                .contains("\"department\":\"CSE\"")
                .contains("registeredAt");
        StudentRegisteredEvent parsed = mapper.readValue(json, StudentRegisteredEvent.class);
        assertThat(parsed).isEqualTo(event);
    }
}
