# Day 09 - Spring Cloud Gateway

API Gateway in front of the student, course and marks microservices.
Clients now send every request to one address - the gateway on
port 8080 - and the gateway routes each request to the right service,
finding service instances through the Eureka registry.

## Architecture

```text
                         +-------------------+
                         |   Eureka Server   |
                         |       8761        |
                         +---------+---------+
                                   ^
              registration + registry lookup (lb://)
                                   |
+----------+   /api/**   +---------+---------+      /students/**
|  Client  | ----------> |    API Gateway    | ----------------> student-service (8081, studentdb)
| (Postman)|             |       8080        |      /courses/**
+----------+             |                   | ----------------> course-service  (8082, coursedb)
                         |                   |      /marks/**
                         +-------------------+ ----------------> marks-service   (8083, marksdb)
```

- **api-gateway** (8080) - Spring Cloud Gateway. Single entry point,
  route matching, `StripPrefix` filter, load-balanced forwarding.
- **eureka-server** (8761) - discovery server from Day 08. The gateway
  and all three services register here.
- **student-service** (8081, `studentdb`), **course-service**
  (8082, `coursedb`), **marks-service** (8083, `marksdb`) - unchanged
  from Day 08, each with its own MySQL database.

## Routes

Routes are configured in `api-gateway/src/main/resources/application.yml`:

| Public path (through gateway) | Route id | Destination | Path received by service |
| --- | --- | --- | --- |
| `/api/students/**` | `student-service` | `lb://student-service` | `/students/**` |
| `/api/courses/**` | `course-service` | `lb://course-service` | `/courses/**` |
| `/api/marks/**` | `marks-service` | `lb://marks-service` | `/marks/**` |

Two ideas do the work:

- **`lb://` (discovery-based routing)** - the gateway does not know any
  service host name or port. It asks Eureka for instances of the named
  service and the load balancer picks one. If a service moves to another
  port or a second instance starts, no gateway configuration changes.
- **`StripPrefix=1` filter** - removes the first path segment (`/api`)
  before forwarding, so `/api/students/1` arrives at student-service as
  `/students/1`, which is the path its controller already exposes. The
  services needed no code changes for the gateway.

The configured routes can be inspected at
`GET http://localhost:8080/actuator/gateway/routes`.

## Run order

Start MySQL first, then the applications in this order (each in its
own terminal, from its folder, with `mvn spring-boot:run`):

1. `eureka-server` - wait until http://localhost:8761 opens
2. `course-service`, `marks-service`, `student-service` - check the
   Eureka dashboard shows all three as UP
3. `api-gateway` - last, so its first registry fetch already sees the
   services

Database credentials come from the `DB_USERNAME` / `DB_PASSWORD`
environment variables (local defaults in each `application.properties`).
The gateway has no database. Tests use an in-memory test database,
while the applications themselves use MySQL.

## Requests through the gateway

```bash
# Students
curl http://localhost:8080/api/students
curl http://localhost:8080/api/students/1
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"studentName":"Rahul Verma","department":"CSE","email":"rahul@example.com","marks":85.0}'

# Enrol student 1 in course 2 (student-service still validates the
# course through its OpenFeign call to course-service)
curl -X POST http://localhost:8080/api/students/1/enroll/2
curl -X POST http://localhost:8080/api/students/1/enroll/9999   # 404

# Courses
curl http://localhost:8080/api/courses
curl http://localhost:8080/api/courses/2

# Marks
curl http://localhost:8080/api/marks
curl http://localhost:8080/api/marks/student/1
```

Expected output: the same JSON the services return directly, for
example `GET /api/students` returns the seeded students
(Munna Kumar, Ananya Sharma) and enrolment returns the student with
course "Spring Boot", 4 credits. Output screenshots are in
`screenshots/`, and the Postman collection in `postman/` sends every
request through the gateway.

## Direct access vs gateway access

| | Direct service access | Through the gateway |
| --- | --- | --- |
| Address the client uses | One host:port per service (8081, 8082, 8083) | One address for everything (8080) |
| Path | `/students`, `/courses`, `/marks` | `/api/students`, `/api/courses`, `/api/marks` |
| Client must know | Every service location; breaks if a service moves | Only the gateway; service locations come from Eureka |
| Load balancing | Client picks an instance itself | Gateway load-balances across registered instances (`lb://`) |
| Cross-cutting concerns | Repeated in every service | One place for logging, security, rate limiting, CORS |
| Response body | Service JSON | Same service JSON, unchanged |

Try both and compare - the data is identical, only the entry point
differs:

```bash
curl http://localhost:8081/students        # direct
curl http://localhost:8080/api/students    # through gateway
```

## Project structure

```text
Day-09-Spring-Cloud-Gateway/
|-- api-gateway/        # port 8080, routes in application.yml
|-- eureka-server/      # port 8761
|-- student-service/    # port 8081, studentdb
|-- course-service/     # port 8082, coursedb
|-- marks-service/      # port 8083, marksdb
|-- database/
|   `-- databases.sql
|-- postman/
|   `-- Microservices-Day09.postman_collection.json
|-- screenshots/
`-- README.md
```

## Tests

```bash
cd api-gateway && mvn test   # route configuration tests
```

`GatewayRoutesTest` checks that exactly three routes are configured,
each matching its `/api/...` path and forwarding to the matching
`lb://` service. The student, course, marks and eureka modules keep
their Day 08 tests.

## Explanation points

- An API gateway is a single entry point in front of microservices:
  clients talk to the gateway, not to individual services.
- A route = id + destination URI + predicates (when to match, here
  `Path=/api/.../**`) + filters (how to modify the request, here
  `StripPrefix=1`).
- `lb://student-service` is discovery-based routing: Eureka supplies
  the instances, Spring Cloud LoadBalancer picks one per request.
- The gateway itself registers with Eureka like any other service and
  fetches the registry to resolve routes.
- Cross-cutting concerns such as authentication, rate limiting,
  logging and CORS belong in the gateway instead of every service.
- Spring Cloud Gateway is built on Spring WebFlux/Netty (non-blocking),
  so the gateway module must not also use `spring-boot-starter-web`.
