# Day 07 - Monolith to Microservices

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: microservices, service decomposition, database per
service, inter-service communication with `RestTemplate`.

## From monolith to microservices

Until Day 06 everything ran as one application with one database.
Day 07 splits it by business capability into two independently
runnable Spring Boot services:

```text
                        +----------------------+
  Client / Postman ---> |  student-service     |  port 8081
                        |  students CRUD       |  database: studentdb
                        |  enrolment           |
                        +----------+-----------+
                                   |  REST call (RestTemplate)
                                   |  GET /courses/{id}
                        +----------v-----------+
                        |  course-service      |  port 8082
                        |  courses CRUD        |  database: coursedb
                        +----------------------+
```

| Service | Port | Database | Owns |
| --- | --- | --- | --- |
| `student-service` | 8081 | `studentdb` | students, enrolment reference |
| `course-service` | 8082 | `coursedb` | courses |

## Key design points

- **Database per service:** each service has its own MySQL database
  and only accesses its own tables. `students.course_id` is a plain
  reference value, not a foreign key - there are no joins across
  service databases.
- **Inter-service communication:** enrolment
  (`POST /students/{id}/enroll/{courseId}`) validates the course by
  calling `GET http://localhost:8082/courses/{id}` through
  `CourseClient` (a `RestTemplate` wrapper). A 404 from the course
  service becomes `CourseNotFoundException` here.
- **Shared contract, not shared code:** the student service defines
  its own `CourseDto` for the JSON it consumes. Services can be
  changed and deployed independently as long as the REST contract
  holds.
- **Configuration:** the course service URL is externalised as
  `course-service.base-url` (`COURSE_SERVICE_URL` env var), so no
  address is hardcoded in Java code.

## Endpoints

Student service (8081):

| Method | Endpoint | Notes |
| --- | --- | --- |
| GET | `/students` | list students |
| GET | `/students/{id}` | 404 if missing |
| POST | `/students` | 201 created |
| POST | `/students/{id}/enroll/{courseId}` | calls course-service, stores course id |
| DELETE | `/students/{id}` | 204 |

Course service (8082):

| Method | Endpoint | Notes |
| --- | --- | --- |
| GET | `/courses` | list courses |
| GET | `/courses/{id}` | 404 if missing |
| POST | `/courses` | 201 created |
| DELETE | `/courses/{id}` | 204 |

## How to run

Start both services (two terminals), course service first:

```bash
cd Day-07-Microservices/course-service
mvn spring-boot:run        # http://localhost:8082

cd Day-07-Microservices/student-service
mvn spring-boot:run        # http://localhost:8081
```

Try the flow (or import the Postman collection):

```bash
curl http://localhost:8082/courses
curl http://localhost:8081/students
curl -X POST http://localhost:8081/students/1/enroll/2
curl -X POST http://localhost:8081/students/1/enroll/9999   # 404 from course-service
```

Tests: `mvn test` inside each service. The student-service
enrolment tests mock `CourseClient`, so they run without the course
service; the course-service tests use MockMvc.

## Project structure

```text
Day-07-Microservices/
|-- student-service/     (port 8081, studentdb)
|   |-- pom.xml
|   `-- src/main/java/com/wipro/talentnext/studentservice/
|       |-- client/CourseClient.java      (RestTemplate call)
|       |-- controller/StudentController.java
|       |-- dto/CourseDto.java, EnrolmentResponse.java
|       |-- model/Student.java            (courseId reference only)
|       |-- repository/, service/, exception/, config/
|-- course-service/      (port 8082, coursedb)
|   |-- pom.xml
|   `-- src/main/java/com/wipro/talentnext/courseservice/
|       |-- controller/CourseController.java
|       |-- model/Course.java
|       `-- repository/, service/, exception/, config/
|-- database/databases.sql
|-- postman/Microservices-Day07.postman_collection.json
|-- screenshots/
`-- README.md
```

## Key points for explanation

- **Why split:** each service can be developed, deployed and scaled
  independently; a failure or change in courses does not require
  redeploying students.
- **Decomposition by capability:** students and courses are separate
  business capabilities with separate data, which is the natural
  seam that already existed in the monolith (Day 03 relationships).
- **Data ownership:** a service only writes its own database.
  Cross-service data is fetched over REST and referenced by id.
- **Trade-offs:** network calls can fail or be slow, and there is no
  single transaction across services - later days add service
  discovery, an API gateway and resilience patterns for exactly
  these problems.
