# Day 05 - Spring Testing and Mocking

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: JUnit 5, Mockito (`@Mock`, `@InjectMocks`,
`when()`/`thenReturn()`, `verify()`), MockMvc (`@WebMvcTest`).

The application under test is the Student Management API from Day 04
(custom exceptions, global exception handling, validation). Day 05
adds the test suite for it in three layers.

## Exercise 1: JUnit tests for StudentService

`StudentServiceTest` - 9 tests, Arrange-Act-Assert style:

- create returns the saved student with its generated id
- get by id returns the student; a missing id throws
  `StudentNotFoundException`
- get all returns the full list
- update changes the stored fields
- delete removes an existing student; a missing id throws
- marks outside 0-100 throw `InvalidMarksException`
- a duplicate email throws `DuplicateStudentException`

## Exercise 2: Mockito - mocking the repository

`StudentServiceMockitoTest` - 6 tests:

- `@Mock` creates a fake `StudentRepository`; `@InjectMocks` injects
  it into a real `StudentService`
- `when(...).thenReturn(...)` stubs repository behaviour
- `verify(..., times(1))` checks `save()` / `findById()` /
  `deleteById()` are called exactly once
- `ArgumentCaptor` checks the exact student object passed to `save()`
- `verify(..., never())` proves `save()` is **not** called when a
  duplicate email or invalid marks reject the request

## Exercise 3: MockMvc tests for the REST endpoints

`StudentControllerMockMvcTest` - 8 tests with `@WebMvcTest` and a
mocked service, checking the HTTP contract:

| Request | Expected |
| --- | --- |
| GET `/students` | 200 + JSON list |
| GET `/students/1` | 200 + student JSON |
| GET `/students/9999` | 404 + error body |
| POST `/students` (valid) | 201 + `Location` header |
| POST `/students` (duplicate email) | 409 + error body |
| POST `/students` (empty name, bad email, marks 150) | 400 + field errors |
| PUT `/students/1` | 200 + updated JSON |
| DELETE `/students/1` | 204, service called |

## How to run

```bash
cd Day-05-Spring-Testing
mvn test
```

Expected result: **23 tests run, 0 failures**. The service and
Mockito tests need no Spring context or database; the MockMvc tests
load only the web layer. To run the application itself against MySQL
`studentdb`: `mvn spring-boot:run`, then use the Postman collection.

## Project structure

```text
Day-05-Spring-Testing/
|-- pom.xml
|-- database/studentdb.sql
|-- postman/Student-Management-Day05.postman_collection.json
|-- screenshots/
|-- src/
|   |-- main/    (Student Management API from Day 04)
|   `-- test/java/com/wipro/talentnext/studentmanagement/
|       |-- StudentServiceTest.java            (Exercise 1: JUnit)
|       |-- StudentServiceMockitoTest.java     (Exercise 2: Mockito)
|       `-- StudentControllerMockMvcTest.java  (Exercise 3: MockMvc)
`-- README.md
```

## Key points for explanation

- **Unit vs integration tests**: unit tests check one class in
  isolation with its dependencies mocked; they are fast and pinpoint
  failures. MockMvc tests check the web layer contract without a
  running server or database.
- **Mocking** replaces a real dependency with a fake whose behaviour
  the test controls: stub with `when().thenReturn()`, then `verify()`
  the interactions. `verify(never())` is how a test proves a rejected
  request never reaches the database.
- **`@Mock` / `@InjectMocks`**: Mockito creates the mock repository
  and injects it into the service constructor, the same way Spring
  would inject the real bean.
- **`@WebMvcTest`** loads only controllers, validation and exception
  handlers; the service is replaced with `@MockitoBean`, so status
  codes, JSON shape and headers are tested exactly as clients see
  them.
- **Arrange-Act-Assert** keeps each test readable: set up stubs, call
  the method, assert the outcome. `@DisplayName` states the intent in
  plain words, which is what shows in the test report.
- Tests double as documentation: the 201/404/409/400 cases from
  Day 04 are now locked in, so a future change that breaks them fails
  the build immediately.
