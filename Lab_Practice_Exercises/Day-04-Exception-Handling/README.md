# Day 04 - Exception Handling and REST API Validation

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: custom exceptions, `@ControllerAdvice`, `@ExceptionHandler`,
Bean Validation with `@Valid` and validation annotations.

## Exercise 1: Custom exceptions

| Exception | Thrown when | HTTP status |
| --- | --- | --- |
| `StudentNotFoundException` | student id does not exist | 404 Not Found |
| `DuplicateStudentException` | email is already registered | 409 Conflict |
| `InvalidMarksException` | marks are outside 0-100 | 400 Bad Request |

All three extend `RuntimeException` and carry a clear message, for
example `Student not found with id: 9999`.

## Exercise 2: Global exception handling

`GlobalExceptionHandler` is annotated with `@ControllerAdvice`, so it
applies to every controller. Each `@ExceptionHandler` method converts
one exception type into the same standard error body:

```json
{
  "timestamp": "2026-12-22T18:40:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 9999",
  "path": "/students/9999",
  "fieldErrors": {}
}
```

Controllers and the service only throw exceptions; there is no
try/catch and no error-response building outside the handler. A final
handler for `Exception` returns a generic 500 without leaking
internal details.

## Exercise 3: Validation

`StudentRequest` carries the validation annotations, and the
controller parameters are annotated with `@Valid`:

| Rule | Annotation |
| --- | --- |
| Student name cannot be empty | `@NotBlank(message = "Student name cannot be empty")` |
| Email must be valid | `@Email(message = "Email must be valid")` |
| Marks must be between 0 and 100 | `@DecimalMin("0.0")` and `@DecimalMax("100.0")` |

Invalid requests return 400 with one message per field:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/students",
  "fieldErrors": {
    "studentName": "Student name cannot be empty",
    "email": "Email must be valid",
    "marks": "Marks must be between 0 and 100"
  }
}
```

The service also checks the marks range and throws
`InvalidMarksException`, so the rule holds even for callers that do
not go through `@Valid`.

## Endpoints

| Method | Endpoint | Success | Errors |
| --- | --- | --- | --- |
| GET | `/students` | 200 | - |
| GET | `/students/{id}` | 200 | 404 |
| POST | `/students` | 201 | 400 validation, 409 duplicate email |
| PUT | `/students/{id}` | 200 | 400 validation, 404, 409 |
| DELETE | `/students/{id}` | 204 | 404 |

## Project structure

```text
Day-04-Exception-Handling/
|-- pom.xml
|-- database/studentdb.sql
|-- postman/Student-Management-Day04.postman_collection.json
|-- screenshots/
|-- src/
|   |-- main/
|   |   |-- java/com/wipro/talentnext/studentmanagement/
|   |   |   |-- StudentManagementApplication.java
|   |   |   |-- config/DataInitializer.java
|   |   |   |-- controller/StudentController.java   (@Valid)
|   |   |   |-- dto/StudentRequest.java             (validation annotations)
|   |   |   |-- exception/StudentNotFoundException.java
|   |   |   |-- exception/DuplicateStudentException.java
|   |   |   |-- exception/InvalidMarksException.java
|   |   |   |-- exception/GlobalExceptionHandler.java  (@ControllerAdvice)
|   |   |   |-- exception/ErrorResponse.java
|   |   |   |-- model/Student.java
|   |   |   |-- repository/StudentRepository.java
|   |   |   `-- service/StudentService.java         (throws custom exceptions)
|   |   `-- resources/application.properties        (MySQL: studentdb)
|   `-- test/
`-- README.md
```

## How to run

Prerequisites: JDK 17+, Maven, MySQL on `localhost:3306`
(`DB_USERNAME` / `DB_PASSWORD` env vars if not root/root).

```bash
cd Day-04-Exception-Handling
mvn spring-boot:run
```

Try the error cases (or import the Postman collection):

```bash
# 404 - StudentNotFoundException
curl http://localhost:8080/students/9999

# 400 - marks validation
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"Test","department":"CSE","email":"test@example.com","marks":150}'

# 400 - empty name and invalid email together
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"","department":"CSE","email":"bad","marks":70}'

# 409 - duplicate email (munna@example.com is seeded)
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"Copy","department":"CSE","email":"munna@example.com","marks":80}'
```

Automated tests: `mvn test` covers every custom exception and every
validation rule through the HTTP status and error body, plus
service-level exception tests. The tests use an in-memory test
database; the application itself uses MySQL `studentdb`.

## Key points for explanation

- **Custom exceptions** make business failures explicit and readable:
  the service throws `StudentNotFoundException` instead of returning
  null or building error responses.
- **`@ControllerAdvice`** centralises error handling for all
  controllers; **`@ExceptionHandler`** maps one exception type to one
  response. Adding a new exception means adding one handler method.
- **Status codes carry meaning**: 400 for invalid input, 404 for a
  missing resource, 409 for a conflict with existing data, 500 only
  for unexpected failures.
- **`@Valid`** triggers Bean Validation on the request body before the
  controller method runs; failures throw
  `MethodArgumentNotValidException`, which the handler converts into
  per-field messages.
- **Validation annotations** (`@NotBlank`, `@Email`, `@DecimalMin`,
  `@DecimalMax`) declare the rules on the DTO fields, next to the data
  they protect, instead of scattering if-checks through the code.
- A **standard error body** (timestamp, status, error, message, path,
  fieldErrors) makes the API predictable for clients and Postman
  testing.
