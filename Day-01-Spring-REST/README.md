# Day 01 - Spring REST API Fundamentals

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: Spring REST, HTTP methods, REST architecture.

## Exercise 1: Spring Boot Student Management Application

Implemented:

1. A Spring Boot project (`student-management`, Java 17, Spring Boot 3.4.1).
2. A `Student` class with `studentId`, `studentName`, `department`, `email`
   and `marks`.
3. A `StudentController` (with a `StudentService` holding the CRUD logic).
4. REST endpoints for full CRUD:

| Method | Endpoint | Description | Success | Error |
| --- | --- | --- | --- | --- |
| GET | `/students` | List all students | 200 OK | - |
| GET | `/students/{id}` | Get one student | 200 OK | 404 Not Found |
| POST | `/students` | Create a student | 201 Created | 409 Conflict (duplicate id) |
| PUT | `/students/{id}` | Update a student | 200 OK | 404 Not Found |
| DELETE | `/students/{id}` | Delete a student | 204 No Content | 404 Not Found |

Day 01 is REST fundamentals, so data is stored in memory
(`ConcurrentHashMap` in `StudentService`) and resets on restart. Two sample
students (ids 1 and 2) are loaded at startup. Database persistence with
Spring Data JPA and MySQL is Day 02.

## Project structure

```text
Day-01-Spring-REST/
|-- pom.xml
|-- postman/
|   `-- Student-Management-Day01.postman_collection.json
|-- screenshots/
|-- src/
|   |-- main/
|   |   |-- java/com/wipro/talentnext/studentmanagement/
|   |   |   |-- StudentManagementApplication.java
|   |   |   |-- controller/StudentController.java
|   |   |   |-- model/Student.java
|   |   |   `-- service/StudentService.java
|   |   `-- resources/application.properties
|   `-- test/java/com/wipro/talentnext/studentmanagement/
|       |-- StudentControllerTest.java
|       `-- StudentManagementApplicationTests.java
`-- README.md
```

## How to run

Prerequisites: JDK 17+ and Maven.

```bash
cd Day-01-Spring-REST
mvn spring-boot:run
```

The API starts on <http://localhost:8080>.

Run the automated tests (MockMvc tests covering every endpoint):

```bash
mvn test
```

## Exercise 2: Test all endpoints using Postman

Import `postman/Student-Management-Day01.postman_collection.json` into
Postman and run the requests in order, or use the examples below.

### 1. GET all students

```bash
curl http://localhost:8080/students
```

```json
[
  {"studentId":1,"studentName":"Munna Kumar","department":"CSE","email":"munna@example.com","marks":92.5},
  {"studentId":2,"studentName":"Ananya Sharma","department":"ECE","email":"ananya@example.com","marks":88.0}
]
```

### 2. GET one student

```bash
curl http://localhost:8080/students/1
```

### 3. POST a new student

```bash
curl -X POST http://localhost:8080/students \
  -H "Content-Type: application/json" \
  -d '{"studentId":3,"studentName":"Rahul Verma","department":"CSE","email":"rahul@example.com","marks":85.0}'
```

Returns `201 Created` with a `Location: /students/3` header. If `studentId`
is omitted, the server generates the next id. Posting an id that already
exists returns `409 Conflict`.

### 4. PUT (update) a student

```bash
curl -X PUT http://localhost:8080/students/3 \
  -H "Content-Type: application/json" \
  -d '{"studentId":3,"studentName":"Rahul Verma","department":"CSE","email":"rahul@example.com","marks":91.0}'
```

### 5. DELETE a student

```bash
curl -X DELETE http://localhost:8080/students/3
```

Returns `204 No Content`. A following `GET /students/3` returns
`404 Not Found`, confirming the deletion.

## Expected output

CRUD operations work through the REST APIs: students can be created, listed,
fetched by id, updated and deleted, with correct HTTP status codes
(200 / 201 / 204 / 404 / 409). Verified by `mvn test` and by the live API
calls recorded in `screenshots/api-test-output.txt`.

## Key points for explanation

- `@RestController` = `@Controller` + `@ResponseBody`; return values are
  written directly as JSON.
- `@RequestMapping("/students")` sets the base path; `@GetMapping`,
  `@PostMapping`, `@PutMapping` and `@DeleteMapping` map HTTP methods.
- `@PathVariable` reads `{id}` from the URL; `@RequestBody` converts the
  JSON request body into a `Student` object (Jackson).
- `ResponseEntity` gives control over the status code, headers and body.
- REST is stateless: each request carries everything the server needs, and
  resources are identified by URLs (`/students/1`).
