# Day 12 - GenAI Exercises: My Notes

These are my notes for the four GenAI exercises. For each one I wrote
the prompt I used, what I got back, and what I checked or changed
myself before using it. The mini-project itself is described in the
[main README](../README.md).

## Exercise 1: Generate sample REST API test cases

**Prompt I used:** "Generate sample REST API test cases for a Student
Management microservices application with student, course and marks
services, including positive, negative and boundary cases with the
expected HTTP status code for each."

**Test cases I kept from the response** (I removed duplicates and
cases for endpoints this project does not have, like login):

| # | Case | Request | Expected | Implemented as a test? |
| --- | --- | --- | --- | --- |
| 1 | List students | `GET /students` | 200, JSON array | Yes - live run, Postman |
| 2 | Get existing student | `GET /students/1` | 200 | Postman |
| 3 | Get missing student | `GET /students/9999` | 404 | Yes - service tests |
| 4 | Register valid student | `POST /students` valid body | 201 | Yes - live run |
| 5 | Register with invalid email | `POST /students` email `not-an-email` | 400 | Yes - `OpenApiDocumentationTest` |
| 6 | Register with empty name | `POST /students` name `""` | 400 | Validation rule added |
| 7 | Register with marks above 100 | `POST /students` marks `150` | 400 | Validation rule added |
| 8 | Register duplicate email | `POST /students` existing email | 409 | Yes - `OpenApiDocumentationTest` |
| 9 | Enrol in existing course | `POST /students/1/enroll/2` | 200 `ENROLLED` | Yes - enrolment tests (mocked course call) |
| 10 | Enrol in missing course | `POST /students/1/enroll/9999` | 404, not masked by fallback | Yes - circuit breaker tests |
| 11 | Enrol while course-service is down | `POST /students/1/enroll/2` | 202 `PENDING_COURSE_SERVICE` | Yes - circuit breaker tests |
| 12 | Delete existing student | `DELETE /students/3` | 204 | Postman |
| 13 | Delete missing student | `DELETE /students/9999` | 404 | Service logic + Postman |
| 14 | List courses / get course | `GET /courses`, `GET /courses/2` | 200 | Yes - course controller tests |
| 15 | Get missing course | `GET /courses/9999` | 404 | Yes - course controller tests |
| 16 | Create marks with negative value | `POST /marks` marksObtained `-5` | 400 | Validation rule already present |
| 17 | Marks for one student | `GET /marks/student/1` | 200, only that student's records | Yes - marks controller tests |
| 18 | Received Kafka events | `GET /marks/events/received` | 200, stored events | Yes - consumer tests |
| 19 | Gateway routing | `GET /api/students` on port 8080 | Same data as direct 8081 call | Yes - gateway route tests |
| 20 | Swagger document | `GET /v3/api-docs` | 200, OpenAPI JSON | Yes - `OpenApiDocumentationTest` |

My takeaway: the generated list was a good checklist, but I had to
map every case to a real endpoint and status code in my code - for
example the duplicate-email case only became a real 409 after I added
the check in Exercise 4 below; before that it would have failed with
a database error.

## Exercise 2: Explain a Spring Boot exception and debugging steps

**Prompt I used:** "Explain this Spring Boot exception and suggest
debugging steps: `feign.FeignException$ServiceUnavailable: [503]
during [GET] to [http://course-service/courses/2]
[CourseFeignClient#getCourseById(Long)] [Load balancer does not
contain an instance for the service course-service]`, thrown from my
student-service enrolment endpoint."

**Explanation I noted down:**

- The exception is not from my controller code. It is thrown by
  OpenFeign before any HTTP request is sent: the LoadBalancer looked
  up `course-service` in the Eureka registry and found no instance,
  so there was no host/port to call. That is why the message says
  "Load balancer does not contain an instance" instead of a
  connection error.
- Common causes, in the order I check them: course-service is not
  running; course-service is running but has not finished registering
  with Eureka yet (registration and registry fetch take some
  seconds); the `spring.application.name` of the course-service does
  not match the name in `@FeignClient(name = "course-service")`;
  Eureka server itself is down, so nobody can register.
- This is exactly the failure my Resilience4J circuit breaker is
  configured for: the fallback returns 202
  `PENDING_COURSE_SERVICE` instead of a 500, and after repeated
  failures the circuit opens so calls fail fast.

**Debugging steps I follow:**

1. Open the Eureka dashboard (http://localhost:8761) and check
   whether COURSE-SERVICE is listed as UP.
2. If it is missing, check the course-service console for
   registration errors and confirm it started after Eureka.
3. Call the course-service directly (`curl
   http://localhost:8082/courses/2`) to separate "service down" from
   "discovery problem".
4. Compare `spring.application.name` in course-service
   `application.properties` with the Feign client name.
5. Check the circuit breaker state at
   `http://localhost:8081/actuator/circuitbreakers` - if it is OPEN,
   wait for the half-open trial calls after fixing the cause.

## Exercise 3: Generate sample SQL queries and verify correctness

**Prompt I used:** "Generate sample SQL queries for studentdb
(students), coursedb (courses) and marksdb (marks) tables: students
by department, average marks per department, top student, courses
with at least 4 credits, one student's marks with percentage, and
total marks per student."

**How I verified them:** I ran each query against the seeded sample
data (2 students, 3 courses, 3 marks records - the same rows the
services insert on first startup) and compared the output with what
I calculated by hand. All six queries were correct as generated;
the only change I made was adding `ORDER BY` where the row order
matters for reading the result.

```sql
-- 1. Students in a department, highest marks first
SELECT student_name, marks FROM students
WHERE department = 'CSE' ORDER BY marks DESC;
-- Result: Munna Kumar | 92.5  (1 row) - correct

-- 2. Students and average marks per department
SELECT department, COUNT(*) AS total, AVG(marks) AS average_marks
FROM students GROUP BY department ORDER BY department;
-- Result: CSE | 1 | 92.5 ; ECE | 1 | 88.0 - correct

-- 3. Top student
SELECT student_name, marks FROM students ORDER BY marks DESC LIMIT 1;
-- Result: Munna Kumar | 92.5 - correct

-- 4. Courses with at least 4 credits
SELECT course_name, credits FROM courses
WHERE credits >= 4 ORDER BY course_name;
-- Result: Java Programming | 4 ; Spring Boot | 4 - correct (DBMS, 3, excluded)

-- 5. One student's marks with percentage
SELECT subject, marks_obtained, max_marks,
       marks_obtained * 100.0 / max_marks AS percentage
FROM marks WHERE student_id = 1 ORDER BY subject;
-- Result: Java Programming 92.5% ; Spring Boot 90.0% - correct

-- 6. Total marks per student
SELECT student_id, COUNT(*) AS subjects,
       SUM(marks_obtained) AS total_obtained
FROM marks GROUP BY student_id ORDER BY student_id;
-- Result: student 1 | 2 subjects | 182.5 ; student 2 | 1 | 88.0 - correct
```

Note on the percentage query: multiplying by `100.0` (not `100`)
matters - with integer columns `marks_obtained / max_marks` could do
integer division in some databases and return 0. My columns are
`DOUBLE`, so it works either way here, but I kept the safe form.

## Exercise 4: Review a Spring Boot service class

**Prompt I used:** "Review this Spring Boot service class
(StudentService with registration, enrolment through a Feign client
and a Resilience4J fallback) and identify possible improvements."

**Improvements suggested, and what I did with each:**

1. **Duplicate email handling** - registration relied on the unique
   database constraint, so a duplicate email produced a 500 error.
   *Applied:* `createStudent` now checks `existsByEmail` first and
   throws `DuplicateStudentException`, which the controller maps to
   409 Conflict. Covered by a new test.
2. **Input validation on registration** - the student request body
   was not validated, so an empty name, invalid email or marks
   outside 0-100 reached the database. *Applied:* validation
   annotations on the `Student` fields and `@Valid` in the
   controller, matching what marks-service already did. Covered by
   a new test (invalid email returns 400).
3. **Transactional enrolment** - enrolment reads the student, calls
   course-service, then saves. Wrapping it in `@Transactional` was
   suggested, but the database write is a single `save`, so a
   transaction adds little; holding a transaction open during a
   remote call can also tie up a database connection. *Not applied,*
   for that reason.
4. **Transactional outbox for the Kafka event** - if the service
   crashes after saving the student but before publishing, the
   registration event is lost. An outbox table would fix it.
   *Noted for production;* for this lab the producer already logs
   failures and registration does not depend on the broker.
5. **DTOs instead of exposing the entity** - returning the `Student`
   entity directly couples the API to the table structure.
   *Noted;* acceptable for this lab, and the enrolment response
   already uses a DTO (`EnrolmentResponse`).

## Exercise 5: Backend mini-project

The completed mini-project is this folder: student, course and marks
services with Eureka, API Gateway, Resilience4J, Kafka, MySQL,
Swagger documentation and JUnit/Mockito tests. See the
[main README](../README.md) for the architecture diagram, run order
and the full request walkthrough.
