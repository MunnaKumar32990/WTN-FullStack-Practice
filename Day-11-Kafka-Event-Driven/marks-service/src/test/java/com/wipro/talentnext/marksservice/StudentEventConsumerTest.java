package com.wipro.talentnext.marksservice;

import com.wipro.talentnext.marksservice.event.StudentRegisteredEvent;
import com.wipro.talentnext.marksservice.kafka.StudentEventConsumer;
import com.wipro.talentnext.marksservice.model.ReceivedStudentEvent;
import com.wipro.talentnext.marksservice.repository.ReceivedStudentEventRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Consumer tests: the listener method is called directly with an
 * event, the way Kafka would deliver it, and the stored record is
 * checked. No broker is needed for this.
 */
@ExtendWith(MockitoExtension.class)
class StudentEventConsumerTest {

    @Mock
    private ReceivedStudentEventRepository receivedEventRepository;

    private final StudentRegisteredEvent event = new StudentRegisteredEvent(
            7L, "Priya Nair", "priya@example.com", "CSE",
            Instant.parse("2026-12-27T10:15:30Z"));

    @Test
    @DisplayName("a received registration event is stored for display")
    void storesReceivedEvent() {
        when(receivedEventRepository.existsByStudentId(7L)).thenReturn(false);
        StudentEventConsumer consumer = new StudentEventConsumer(receivedEventRepository);

        consumer.handle(event);

        ArgumentCaptor<ReceivedStudentEvent> captor =
                ArgumentCaptor.forClass(ReceivedStudentEvent.class);
        verify(receivedEventRepository).save(captor.capture());
        ReceivedStudentEvent stored = captor.getValue();
        assertThat(stored.getStudentId()).isEqualTo(7L);
        assertThat(stored.getStudentName()).isEqualTo("Priya Nair");
        assertThat(stored.getEmail()).isEqualTo("priya@example.com");
        assertThat(stored.getDepartment()).isEqualTo("CSE");
        assertThat(stored.getRegisteredAt()).isEqualTo(event.registeredAt());
        assertThat(stored.getReceivedAt()).isNotNull();
    }

    @Test
    @DisplayName("a duplicate delivery is skipped (at-least-once delivery)")
    void duplicateEventIsSkipped() {
        when(receivedEventRepository.existsByStudentId(7L)).thenReturn(true);
        StudentEventConsumer consumer = new StudentEventConsumer(receivedEventRepository);

        consumer.handle(event);

        verify(receivedEventRepository, never())
                .save(org.mockito.ArgumentMatchers.any(ReceivedStudentEvent.class));
    }
}
