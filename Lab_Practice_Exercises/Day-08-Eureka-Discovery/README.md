# Day 08 - Netflix OSS and Spring Cloud: Eureka Discovery and OpenFeign

Service discovery for the microservices from Day 07, plus a new
marks-service. Instead of hard-coding host and port for every call,
each service registers with a Eureka discovery server and finds the
others by name.

## Architecture

```
                        +----------------------+
                        |   eureka-server      |
                        |   port 8761          |
                        |   service registry   |
                        +----------^-----------+
                                   | register + heartbeat
              +--------------------+--------------------+
              |                    |                    |
   +----------+--------+ +---------+---------+ +--------+----------+
   | student-service   | | course-service    | | marks-service     |
   | port 8081         | | port 8082         | | port 8083         |
   | MySQL studentdb   | | MySQL coursedb    | | MySQL marksdb     |
   +----------+--------+ +---------^---------+ +-------------------+
              |                    |
              +---- OpenFeign -----+
                    (name: course-service,
                     LoadBalancer picks an instance)
```

| Service | Port | Database | Registers as |
| --- | --- | --- | --- |
| eureka-server | 8761 | - | - (the registry itself) |
| student-service | 8081 | studentdb | `student-service` |
| course-service | 8082 | coursedb | `course-service` |
| marks-service | 8083 | marksdb | `marks-service` |

## What each exercise covers

1. **Eureka Discovery Server** - `eureka-server` with
   `@EnableEurekaServer`. It does not register with itself
   (`register-with-eureka=false`, `fetch-registry=false`).
2. **Register Student Service** - Eureka client dependency,
   `spring.application.name=student-service` and
   `eureka.client.service-url.defaultZone=http://localhost:8761/eureka/`.
3. **Register Course Service** - same setup, name `course-service`.
4. **Register Marks Service** - new service on port 8083 with its own
   `marksdb`; `studentId` in a marks record is only a reference value.
5. **Verify on the dashboard** - open http://localhost:8761 and check
   that STUDENT-SERVICE, COURSE-SERVICE and MARKS-SERVICE are listed
   as registered instances (UP). The same data is available as JSON
   at http://localhost:8761/eureka/apps.
6. **Service-to-service communication** - enrolment in
   student-service now calls course-service through an OpenFeign
   client declared with `@FeignClient(name = "course-service")`.
   Spring Cloud LoadBalancer resolves that name through Eureka and
   picks a live instance, so no course-service URL is configured in
   student-service any more.

## Run order

Start MySQL, then start the services in this order (Eureka first, so
the others can register as soon as they come up):

```bash
# 1. discovery server
cd eureka-server && mvn spring-boot:run

# 2. the three services (separate terminals, any order)
cd course-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
cd student-service && mvn spring-boot:run
```

Database credentials come from the `DB_USERNAME` / `DB_PASSWORD`
environment variables (local default `root` / `root`); each database
is created if it does not exist. `database/databases.sql` has the
schema and check queries.

Then open the Eureka dashboard: http://localhost:8761 - all three
services should appear under "Instances currently registered with
Eureka". Registration can take a few seconds after a service starts.

## Endpoints

student-service (8081):

| Method | Path | Result |
| --- | --- | --- |
| GET | `/students` | list students |
| GET | `/students/{id}` | one student, 404 if missing |
| POST | `/students` | create, 201 |
| POST | `/students/{id}/enroll/{courseId}` | enrol via Feign call to course-service, 404 if student or course missing |
| DELETE | `/students/{id}` | delete, 204 |

course-service (8082): `GET /courses`, `GET /courses/{id}`,
`POST /courses` (201), `DELETE /courses/{id}` (204).

marks-service (8083): `GET /marks`, `GET /marks/{id}`,
`GET /marks/student/{studentId}`, `POST /marks` (201),
`DELETE /marks/{id}` (204).

Every service also exposes `GET /actuator/health`.

## Example flow

```bash
# registered services (JSON form of the dashboard)
curl http://localhost:8761/eureka/apps -H "Accept: application/json"

curl http://localhost:8082/courses
curl http://localhost:8081/students
curl http://localhost:8083/marks
curl http://localhost:8083/marks/student/1

# enrolment: student-service finds course-service through Eureka
# and calls it with OpenFeign + LoadBalancer
curl -X POST http://localhost:8081/students/1/enroll/2

# unknown course -> 404 from course-service, passed back as 404
curl -X POST http://localhost:8081/students/1/enroll/9999
```

Expected enrolment response:

```json
{
  "studentId": 1,
  "studentName": "Munna Kumar",
  "courseId": 2,
  "courseName": "Spring Boot",
  "credits": 4
}
```

Seed data: students Munna Kumar and Ananya Sharma; courses Java
Programming, Spring Boot and DBMS; marks for students 1 and 2.

## Tests

Each service has its own tests; they use an in-memory test database
and the Eureka client is disabled in tests, so no registry is needed
to run them. The applications themselves use MySQL and Eureka.

```bash
cd student-service && mvn test   # enrolment logic, Feign client mocked
cd course-service && mvn test
cd marks-service && mvn test
cd eureka-server && mvn test
```

## Explanation points

- **Why discovery:** hard-coded URLs break when instances move,
  scale out, or run on different ports. With Eureka, a caller only
  knows the service name (`course-service`).
- **Registry and heartbeat:** each instance registers on startup and
  renews its lease with heartbeats (every 30 seconds by default). If
  heartbeats stop, Eureka evicts the instance, so callers stop being
  sent to it.
- **Client-side load balancing:** the caller fetches the registry,
  caches it, and LoadBalancer chooses an instance per request
  (round-robin by default). There is no central proxy in this setup.
- **OpenFeign:** the HTTP call is declared as an annotated Java
  interface (`@FeignClient`, `@GetMapping`); Feign generates the
  implementation, including resolving the service name through the
  load balancer.
- **Run order matters:** Eureka first, then the services; a service
  that starts before the registry keeps retrying registration in the
  background.
- **Database per service** still holds: studentdb, coursedb and
  marksdb are separate, and references between services are plain id
  values validated over REST.

## Structure

```
Day-08-Eureka-Discovery/
├── eureka-server/      # discovery server, port 8761
├── student-service/    # port 8081, studentdb, Feign client
├── course-service/     # port 8082, coursedb
├── marks-service/      # port 8083, marksdb
├── database/databases.sql
├── postman/
└── screenshots/
```
