# Day 12 - GenAI and Backend Mini-Project

## Student Management Microservices Application

This is the backend mini-project that brings the previous days
together into one application: student registration, course
management and marks management as independent microservices, with
Eureka service discovery, an API Gateway as the single entry point,
a Resilience4J circuit breaker on the enrolment call, Kafka events
for student registration, MySQL databases, Swagger API documentation
and JUnit/Mockito tests.

The GenAI exercises (test cases, exception explanation, SQL queries,
service-class review) are written up in
[genai-notes/GENAI-NOTES.md](genai-notes/GENAI-NOTES.md).

## Architecture

![Architecture diagram](docs/architecture-diagram.svg)

| Component | Port | Responsibility |
| --- | --- | --- |
| API Gateway | 8080 | Single entry point; routes `/api/students/**`, `/api/courses/**`, `/api/marks/**` using Eureka discovery (`lb://`) |
| Student Service | 8081 | Student registration and enrolment; publishes `student-events` to Kafka; circuit breaker on the course call |
| Course Service | 8082 | Course management; validates enrolments |
| Marks Service | 8083 | Marks management; consumes `student-events` from Kafka |
| Eureka Server | 8761 | Service registry - every service registers here and finds the others by name |
| Kafka | 9092 | Event broker, topic `student-events` |
| MySQL | 3306 | `studentdb`, `coursedb`, `marksdb` - one database per service |

Each service owns its database. There are no foreign keys across
services: `students.course_id` and `marks.student_id` are plain
reference values, and consistency between services is handled with
REST calls (enrolment validation) and Kafka events (registration).

## How the pieces work together

- **Registration:** `POST /students` saves the student and publishes
  a `StudentRegisteredEvent` to the `student-events` topic.
  Marks-service consumes it and stores it, visible at
  `GET /marks/events/received`. If the broker is down, registration
  still succeeds and the publish failure is logged.
- **Enrolment:** `POST /students/{id}/enroll/{courseId}` asks
  course-service over OpenFeign (found through Eureka, load
  balanced) whether the course exists, then stores the course id.
  The call is protected by a Resilience4J circuit breaker: if
  course-service is down, the fallback answers 202
  `PENDING_COURSE_SERVICE` instead of failing, and a missing student
  or course still returns a proper 404.
- **Gateway:** clients call port 8080 with `/api/...` paths; the
  gateway strips the `/api` prefix and forwards to a service
  instance chosen from the Eureka registry.
- **Swagger:** each business service documents its own API at
  `/swagger-ui.html` (OpenAPI JSON at `/v3/api-docs`).

## Running the project

Prerequisites: Java 17, Maven, MySQL (or Docker for Kafka + MySQL).

1. Start Kafka and MySQL:

   ```bash
   docker compose up -d
   ```

   This starts a single-node Kafka broker (KRaft mode) and MySQL.
   Set `DB_PASSWORD` in your shell first if you do not want the
   local default password; the services read `DB_USERNAME` and
   `DB_PASSWORD` from the environment. If you already run MySQL
   locally, start only Kafka with `docker compose up -d kafka` and
   make sure the credentials match.

2. Create the databases (optional - the services also create them
   on startup), using [database/databases.sql](database/databases.sql).

3. Start the services in this order, each from its own folder with
   `mvn spring-boot:run` (or from your IDE):

   1. `eureka-server` (8761)
   2. `course-service` (8082), `marks-service` (8083),
      `student-service` (8081)
   3. `api-gateway` (8080) last

4. Open http://localhost:8761 - STUDENT-SERVICE, COURSE-SERVICE,
   MARKS-SERVICE and API-GATEWAY should show as UP within about
   30 seconds.

## Walkthrough (through the gateway)

```bash
# Register a student - also publishes the Kafka event
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Priya Nair","department":"CSE","email":"priya@example.com","marks":95.0}'
# 201 Created

# Registering the same email again
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Priya Nair","department":"CSE","email":"priya@example.com","marks":95.0}'
# 409 Conflict

# List students, courses and marks
curl http://localhost:8080/api/students
curl http://localhost:8080/api/courses
curl http://localhost:8080/api/marks

# Enrol student 1 in course 2 (Spring Boot)
curl -X POST http://localhost:8080/api/students/1/enroll/2
# 200 {"studentId":1,...,"courseName":"Spring Boot","credits":4,"status":"ENROLLED"}

# Enrol in a course that does not exist
curl -X POST http://localhost:8080/api/students/1/enroll/9999
# 404 Not Found

# Marks for one student
curl http://localhost:8080/api/marks/student/1

# Registration events consumed by marks-service from Kafka
curl http://localhost:8080/api/marks/events/received
```

Circuit breaker check: stop course-service, repeat the enrolment
call - it returns 202 `PENDING_COURSE_SERVICE`, and
`curl http://localhost:8081/actuator/circuitbreakers` shows the
circuit OPEN after 5 failed calls. Restart course-service, wait for
it to show UP in Eureka, and enrol again to see it close.

Swagger UI per service:

- http://localhost:8081/swagger-ui.html (Student Service API)
- http://localhost:8082/swagger-ui.html (Course Service API)
- http://localhost:8083/swagger-ui.html (Marks Service API)

A ready-made Postman collection with the full flow is in
[postman/Backend-Mini-Project-Day12.postman_collection.json](postman/Backend-Mini-Project-Day12.postman_collection.json).

## Tests

JUnit and Mockito tests cover enrolment logic, the circuit breaker
(fallback, 404 not masked, state transitions), the Kafka producer
and consumer, gateway routes, controller endpoints, and the
Swagger/validation behaviour:

```bash
cd student-service && mvn test
cd course-service && mvn test
cd marks-service && mvn test
cd eureka-server && mvn test
cd api-gateway && mvn test
```

Tests run on an in-memory test database; the services themselves
use MySQL.

## Submission contents

- Source code: `eureka-server/`, `api-gateway/`, `student-service/`,
  `course-service/`, `marks-service/`
- Architecture diagram: [docs/architecture-diagram.svg](docs/architecture-diagram.svg)
- Database scripts: [database/databases.sql](database/databases.sql)
- Postman collection: [postman/](postman/)
- Output screenshots: [screenshots/](screenshots/)
- GenAI exercise notes: [genai-notes/GENAI-NOTES.md](genai-notes/GENAI-NOTES.md)
- `docker-compose.yml` for Kafka and MySQL

## Explanation points

- **Why microservices here:** student, course and marks change for
  different reasons and can be deployed and scaled independently;
  each owns its data, so no service can break another's schema.
- **Discovery:** services register with Eureka and find each other
  by name (`lb://course-service`), so no host or port is hard-coded
  and instances can move or multiply.
- **Gateway:** one entry point for clients, so routing, and later
  security and rate limiting, live in one place instead of in every
  client.
- **Circuit breaker:** when course-service fails, enrolment degrades
  to a clear 202 pending response instead of cascading timeouts;
  client errors (404) are excluded so they are never masked.
- **Kafka events:** registration does not wait for marks-service;
  the event is stored by the broker and consumed when marks-service
  is ready, and the consumer is idempotent against redelivery.
- **Swagger:** each service publishes its own OpenAPI document from
  annotations, so the documentation stays in step with the code.
