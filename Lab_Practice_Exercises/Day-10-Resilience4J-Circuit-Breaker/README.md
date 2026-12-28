# Day 10 - Circuit Breaker using Resilience4J

Protecting the student-service enrolment call to the course-service
with a Resilience4J circuit breaker, so a course-service failure
returns a clear fallback response instead of cascading.

## Applications

| Application | Port | Database | Role |
| --- | --- | --- | --- |
| eureka-server | 8761 | - | Service registry and dashboard |
| api-gateway | 8080 | - | Single entry point, routes `/api/**` |
| student-service | 8081 | `studentdb` | Students, enrolment, **circuit breaker** |
| course-service | 8082 | `coursedb` | Courses |
| marks-service | 8083 | `marksdb` | Marks |

## What was added today

In the student-service:

- `resilience4j-spring-boot3` (2.2.0) dependency, with actuator.
- `@CircuitBreaker(name = "courseService", fallbackMethod = "enrolStudentFallback")`
  on `StudentService.enrolStudent(...)`.
- The fallback returns the same `EnrolmentResponse` shape with
  `status: "PENDING_COURSE_SERVICE"`, course name
  "Course service unavailable - enrolment pending" and 0 credits.
  Nothing is stored, so the enrolment can be retried later. The
  controller answers **202 Accepted** for a fallback response and
  **200 OK** when the student is actually enrolled
  (`status: "ENROLLED"`).
- A missing student or course is a client error, not a service
  failure: `CourseNotFoundException` and `StudentNotFoundException`
  are listed in `ignoreExceptions`, so they are not recorded as
  breaker failures and still return **404** - the fallback never
  masks them.

## Circuit breaker configuration

In `student-service/src/main/resources/application.properties`:

| Property | Value | Meaning |
| --- | --- | --- |
| `slidingWindowType` | `COUNT_BASED` | Judge the last N calls, not a time window |
| `slidingWindowSize` | `5` | The window holds the last 5 calls |
| `minimumNumberOfCalls` | `5` | Failure rate is calculated only after 5 calls |
| `failureRateThreshold` | `50` | Open the circuit when 50% or more of the window failed |
| `waitDurationInOpenState` | `10s` | How long the circuit stays OPEN before trial calls |
| `permittedNumberOfCallsInHalfOpenState` | `3` | Trial calls allowed while HALF_OPEN |
| `automaticTransitionFromOpenToHalfOpenEnabled` | `true` | Move OPEN -> HALF_OPEN automatically after the wait |
| `registerHealthIndicator` | `true` | Show breaker state in `/actuator/health` |
| `ignoreExceptions` | Course/Student not found | 404s do not count as failures |

Actuator endpoints exposed on the student-service: `health`, `info`,
`circuitbreakers` and `circuitbreakerevents`
(`management.health.circuitbreakers.enabled=true` puts the breaker
into the health response).

## Circuit states

```
            failure rate >= 50% (after 5 calls)
  CLOSED ---------------------------------------> OPEN
    ^                                               |
    | trial calls succeed                           | wait 10s
    |                                               v
    +-------------------- HALF_OPEN <---------------+
              trial calls fail -> back to OPEN
```

| State | Behaviour |
| --- | --- |
| CLOSED | Normal operation. Calls go to the course-service and results are recorded in the sliding window. |
| OPEN | Failure threshold crossed. Calls are rejected immediately (`CallNotPermittedException`) and the fallback answers, without waiting on a dead service. |
| HALF_OPEN | After the wait duration, a few trial calls are let through. If they succeed the circuit closes; if they fail it opens again. |

## How to run

Start MySQL and create the databases with `database/databases.sql`
(or let `createDatabaseIfNotExist=true` create them). Set
`DB_USERNAME` / `DB_PASSWORD` if your MySQL login is not the local
default. Then start in this order, each with `mvn spring-boot:run`
from its folder:

1. `eureka-server` - wait for http://localhost:8761
2. `course-service`, `marks-service`, `student-service`
3. `api-gateway` last

Check http://localhost:8761 - STUDENT-SERVICE, COURSE-SERVICE,
MARKS-SERVICE and API-GATEWAY should show UP.

## Simulate the course-service failure

1. Confirm normal enrolment works:
   `curl -X POST http://localhost:8081/students/1/enroll/2`
   -> 200, `"status": "ENROLLED"`, course "Spring Boot".
2. Stop the course-service (Ctrl+C in its terminal).
3. Call enrolment again:
   `curl -X POST http://localhost:8081/students/1/enroll/2`
   -> 202 with the fallback response
   (`"status": "PENDING_COURSE_SERVICE"`).
4. Repeat the enrolment call 5 or more times, then check the state:
   `curl http://localhost:8081/actuator/circuitbreakers`
   -> `"state": "OPEN"`, `"failureRate": "100.0%"`, and
   `notPermittedCalls` increasing on further attempts - those calls
   never reach the course-service.
5. `curl http://localhost:8081/actuator/health` shows the
   `circuitBreakers` component with status `CIRCUIT_OPEN`.
6. Wait 10 seconds and check `/actuator/circuitbreakers` again ->
   `"state": "HALF_OPEN"`.
7. Restart the course-service, wait for it to show UP in Eureka,
   and enrol again. The trial calls succeed, the response is
   `"status": "ENROLLED"` and the circuit returns to CLOSED.
8. Client errors are unaffected throughout:
   `curl -X POST http://localhost:8081/students/1/enroll/9999`
   -> 404 (with the course-service up), and
   `curl -X POST http://localhost:8081/students/9999/enroll/2`
   -> 404.

The same enrolment is available through the gateway:
`curl -X POST http://localhost:8080/api/students/1/enroll/2`.

## Tests

`mvn test` in each module (tests use an in-memory test database;
the services themselves use MySQL):

| Module | Tests | Covers |
| --- | --- | --- |
| student-service | 9 | 3 enrolment tests + 6 circuit breaker tests: fallback on failure, 404 not masked (course and student), circuit opening after repeated failures, configuration values, CLOSED -> OPEN -> HALF_OPEN -> CLOSED transitions |
| course-service | 4 | Course endpoints |
| marks-service | 5 | Marks endpoints |
| eureka-server | 1 | Context loads |
| api-gateway | 5 | Route configuration |

24 tests in total, all passing.

## Structure

```
Day-10-Resilience4J-Circuit-Breaker/
├── eureka-server/      (8761)
├── api-gateway/        (8080)
├── student-service/    (8081, circuit breaker + fallback)
├── course-service/     (8082)
├── marks-service/      (8083)
├── database/databases.sql
├── postman/Microservices-Day10.postman_collection.json
├── screenshots/
└── README.md
```

## Explanation points

- A circuit breaker stops a failing dependency from cascading:
  instead of every request waiting on timeouts to a dead
  course-service, calls fail fast and a fallback answers.
- The breaker watches a sliding window of recent calls. Only after
  the minimum number of calls does it judge the failure rate
  against the threshold, so one early failure does not trip it.
- OPEN is not permanent: after the wait duration the breaker
  half-opens and probes the service with a few trial calls, which
  is how it recovers on its own when the course-service returns.
- The fallback must be honest: here it says the enrolment is
  pending and stores nothing, rather than pretending the student
  was enrolled in a course that was never validated.
- Not every exception is a failure. A 404 for a missing course is
  a correct answer from a healthy service, so it is ignored by
  the breaker and returned to the caller as 404.
- Actuator makes the breaker observable: `/actuator/circuitbreakers`
  for state and metrics, `/actuator/health` for the health view,
  `/actuator/circuitbreakerevents` for recent transitions.
