# Day 06 - API Documentation with Springdoc OpenAPI (Swagger)

**Wipro TalentNext - Backend Hands-On Lab**

Concepts: Springdoc OpenAPI, Swagger UI, `@Tag`, `@Operation`,
`@ApiResponses`, `@Schema`, `@Parameter`.

The Student Management API from the previous days is now documented
with OpenAPI, so every endpoint can be explored and tried from the
browser.

## What was added

1. **Dependency** in `pom.xml`:

   ```xml
   <dependency>
       <groupId>org.springdoc</groupId>
       <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
       <version>2.8.6</version>
   </dependency>
   ```

2. **`OpenApiConfig`** - an `OpenAPI` bean with the API title
   ("Student Management API"), description, version `1.0.0`, contact
   and the local server URL, shown at the top of Swagger UI.

3. **Controller annotations** in `StudentController`:
   - `@Tag(name = "Student Management")` groups the endpoints
   - `@Operation(summary = ..., description = ...)` on every method
   - `@ApiResponses` documenting 200/201/204 success and the
     400/404/409 error responses, with `ErrorResponse` as the error
     schema
   - `@Parameter(example = "1")` on the id path variable

4. **`@Schema` annotations** on `Student`, `StudentRequest` and
   `ErrorResponse` fields, with descriptions and examples
   (for example marks example `91.0`), so Swagger UI shows a
   realistic request body.

5. **Configuration** in `application.properties`:

   ```properties
   springdoc.api-docs.path=/v3/api-docs
   springdoc.swagger-ui.path=/swagger-ui.html
   springdoc.swagger-ui.operationsSorter=method
   springdoc.swagger-ui.tagsSorter=alpha
   ```

## How to run and use Swagger UI

```bash
cd Day-06-Swagger-OpenAPI
mvn spring-boot:run
```

Then open:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

In Swagger UI, expand an endpoint, click **Try it out**, edit the
example request body if needed, and click **Execute** to call the
live API and see the response code and body. Try the error cases
too: create a student with a duplicate email (409), marks above 100
(400), and get a missing id (404).

## Tests

```bash
mvn test
```

`OpenApiDocumentationTest` checks that `/v3/api-docs` returns the
document with the API info, every endpoint summary, the documented
201/400/404/409 responses and schema examples, and that the Swagger
UI page is served. The Day 05 JUnit/Mockito/MockMvc tests are kept,
so the full suite covers both behaviour and documentation.

## Project structure

```text
Day-06-Swagger-OpenAPI/
|-- pom.xml                    (springdoc-openapi dependency)
|-- database/studentdb.sql
|-- postman/Student-Management-Day06.postman_collection.json
|-- screenshots/
|-- src/
|   |-- main/java/com/wipro/talentnext/studentmanagement/
|   |   |-- config/OpenApiConfig.java        (OpenAPI bean)
|   |   |-- controller/StudentController.java (@Tag/@Operation/@ApiResponses)
|   |   |-- dto/StudentRequest.java           (@Schema examples)
|   |   |-- model/Student.java                (@Schema)
|   |   `-- ... (service, repository, exceptions from earlier days)
|   |-- main/resources/application.properties (springdoc paths)
|   `-- test/  (OpenAPI tests + Day 05 test suite)
`-- README.md
```

## Key points for explanation

- **OpenAPI** is the standard format for describing a REST API;
  **Swagger UI** renders that description as interactive
  documentation. **Springdoc** generates the OpenAPI document from
  the Spring controllers at runtime, so the docs stay in sync with
  the code.
- Adding one dependency is enough for basic docs; annotations
  (`@Operation`, `@ApiResponses`, `@Schema`) add summaries, error
  responses and examples that plain code cannot express.
- Documenting **error responses** matters as much as success: clients
  can see the 400/404/409 cases and the `ErrorResponse` shape before
  writing any code.
- The OpenAPI JSON at `/v3/api-docs` is machine-readable - tools can
  import it to generate clients or Postman collections.
- Swagger UI's **Try it out** calls the real endpoints, which makes
  it a quick manual test tool alongside Postman.
