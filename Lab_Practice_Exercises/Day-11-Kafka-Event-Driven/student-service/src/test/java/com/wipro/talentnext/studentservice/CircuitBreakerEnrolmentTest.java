package com.wipro.talentnext.studentservice;

import com.wipro.talentnext.studentservice.client.CourseClient;
import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import com.wipro.talentnext.studentservice.exception.StudentNotFoundException;
import com.wipro.talentnext.studentservice.repository.StudentRepository;
import com.wipro.talentnext.studentservice.service.StudentService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Circuit breaker tests for enrolment. The course-service call is
 * mocked through CourseClient; the breaker itself, its configuration
 * and the fallback are the real ones from application.properties.
 * Student 1 (Munna Kumar) comes from the seed data.
 */
@SpringBootTest
class CircuitBreakerEnrolmentTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockitoBean
    private CourseClient courseClient;

    @BeforeEach
    void resetBreaker() {
        circuitBreakerRegistry.circuitBreaker("courseService").reset();
    }

    @Test
    @DisplayName("course-service failure returns the fallback response and stores nothing")
    void fallbackWhenCourseServiceFails() {
        when(courseClient.getCourseById(2L))
                .thenThrow(new RuntimeException("course-service unreachable"));

        EnrolmentResponse response = studentService.enrolStudent(1L, 2L);

        assertThat(response.status()).isEqualTo("PENDING_COURSE_SERVICE");
        assertThat(response.courseName())
                .isEqualTo("Course service unavailable - enrolment pending");
        assertThat(response.credits()).isZero();
        assertThat(studentRepository.findById(1L).orElseThrow().getCourseId()).isNull();
    }

    @Test
    @DisplayName("missing course still throws CourseNotFoundException, no fallback")
    void missingCourseIsNotMaskedByFallback() {
        when(courseClient.getCourseById(9999L))
                .thenThrow(new CourseNotFoundException(9999L));

        assertThatThrownBy(() -> studentService.enrolStudent(1L, 9999L))
                .isInstanceOf(CourseNotFoundException.class);
        // Ignored exceptions are not recorded as breaker failures.
        assertThat(circuitBreakerRegistry.circuitBreaker("courseService")
                .getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    @DisplayName("missing student still throws StudentNotFoundException, no fallback")
    void missingStudentIsNotMaskedByFallback() {
        assertThatThrownBy(() -> studentService.enrolStudent(9999L, 2L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    @DisplayName("repeated failures open the circuit and later calls skip the course-service")
    void circuitOpensAfterRepeatedFailures() {
        when(courseClient.getCourseById(2L))
                .thenThrow(new RuntimeException("course-service unreachable"));

        for (int i = 0; i < 5; i++) {
            assertThat(studentService.enrolStudent(1L, 2L).status())
                    .isEqualTo("PENDING_COURSE_SERVICE");
        }
        CircuitBreaker breaker = circuitBreakerRegistry.circuitBreaker("courseService");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Circuit is open: fallback answers without calling course-service.
        assertThat(studentService.enrolStudent(1L, 2L).status())
                .isEqualTo("PENDING_COURSE_SERVICE");
        verify(courseClient, times(5)).getCourseById(2L);
    }

    @Test
    @DisplayName("courseService breaker uses the configured threshold and wait duration")
    void breakerConfiguration() {
        CircuitBreakerConfig config = circuitBreakerRegistry
                .circuitBreaker("courseService").getCircuitBreakerConfig();

        assertThat(config.getSlidingWindowSize()).isEqualTo(5);
        assertThat(config.getMinimumNumberOfCalls()).isEqualTo(5);
        assertThat(config.getFailureRateThreshold()).isEqualTo(50f);
        assertThat(config.getWaitIntervalFunctionInOpenState().apply(1))
                .isEqualTo(Duration.ofSeconds(10).toMillis());
        assertThat(config.getPermittedNumberOfCallsInHalfOpenState()).isEqualTo(3);
        assertThat(config.isAutomaticTransitionFromOpenToHalfOpenEnabled()).isTrue();
        assertThat(config.getIgnoreExceptionPredicate()
                .test(new CourseNotFoundException(9999L))).isTrue();
        assertThat(config.getIgnoreExceptionPredicate()
                .test(new StudentNotFoundException(9999L))).isTrue();
        assertThat(config.getIgnoreExceptionPredicate()
                .test(new RuntimeException("service down"))).isFalse();
    }

    @Test
    @DisplayName("states move CLOSED to OPEN to HALF_OPEN and back to CLOSED on recovery")
    void stateTransitions() {
        circuitBreakerRegistry.remove("stateTransitionTest");
        CircuitBreaker breaker = circuitBreakerRegistry.circuitBreaker(
                "stateTransitionTest",
                CircuitBreakerConfig.custom()
                        .slidingWindowSize(5)
                        .minimumNumberOfCalls(5)
                        .failureRateThreshold(50)
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        .permittedNumberOfCallsInHalfOpenState(2)
                        .build());

        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> breaker.executeSupplier(() -> {
                throw new RuntimeException("simulated course-service failure");
            })).isInstanceOf(RuntimeException.class);
        }
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThatThrownBy(() -> breaker.executeSupplier(() -> "ok"))
                .isInstanceOf(CallNotPermittedException.class);

        // After the wait duration the breaker half-opens (done manually
        // here so the test does not sleep for 10 seconds).
        breaker.transitionToHalfOpenState();
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.HALF_OPEN);

        assertThat(breaker.executeSupplier(() -> "ok")).isEqualTo("ok");
        assertThat(breaker.executeSupplier(() -> "ok")).isEqualTo("ok");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }
}
