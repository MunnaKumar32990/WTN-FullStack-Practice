# Screenshots / execution evidence

Student-service on port 8081 with the `courseService` circuit breaker,
exercised with the course-service unavailable so the failure path,
fallback and circuit states can be observed. The full recorded output
is in `api-test-output.txt`.

## Circuit breaker CLOSED

![Circuit closed](01-circuit-closed.svg)

## Enrolment fallback response

![Enrolment fallback](02-enrolment-fallback.svg)

## Circuit breaker OPEN after repeated failures

![Circuit open](03-circuit-open.svg)

## Actuator health with open circuit

![Health circuit open](04-health-circuit-open.svg)

## Circuit breaker HALF_OPEN after the wait duration

![Circuit half open](05-circuit-half-open.svg)

## Missing student still returns 404

![Missing student 404](06-missing-student-404.svg)

## Test summary

![Test summary](07-test-summary.svg)
