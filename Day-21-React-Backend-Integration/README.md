# Day 21 - React Evaluation and Backend Integration

The React frontend now works against the real backend from the
Day 12 mini-project instead of local records. Students and
courses are loaded from the Spring Boot services through the
Spring Cloud Gateway, and registering, editing and deleting a
student sends real API requests. This is the React
mini-project: the complete Student Management frontend.

## Exercises covered

1. **Connect React to Spring Boot APIs** - an API layer in
   `src/api/` (`client.js`, `studentsApi.js`, `coursesApi.js`)
   built on `fetch`, with the base URL in `VITE_API_BASE_URL`.
2. **CRUD from the frontend** - create (Register page), read
   (list and detail pages), update (Edit page) and delete
   (detail page, with confirmation).
3. **Search and filter** - the search box filters the loaded
   students by name or department.
4. **Loading and error states** - every API page shows
   loading, error with Retry, empty and data states.
5. **Mini-project** - the full Student Management frontend:
   protected Students section, public Courses, auth context,
   nested and dynamic routing from the earlier days, now on
   live backend data.

## Architecture

```
Browser (React, http://localhost:5173)
   |  fetch  VITE_API_BASE_URL = http://localhost:8080/api
   v
Spring Cloud Gateway (8080)  -- StripPrefix=1, lb:// routes
   |-- /api/students/** -> student-service (8081, studentdb)
   |-- /api/courses/**  -> course-service  (8082, coursedb)
   |-- /api/marks/**    -> marks-service   (8083, marksdb)
Eureka (8761) for service discovery, Kafka for the
student-registered events, MySQL behind each service.
```

The frontend only knows the gateway address. It never calls a
service port directly, so services can move or scale behind
the gateway without frontend changes.

## UI action to API mapping

| UI action | Request | Success | Errors shown |
| --- | --- | --- | --- |
| Student list | `GET /api/students` | 200 list | error panel + Retry |
| Student detail | `GET /api/students/{id}` | 200 | 404 not-found page |
| Subject marks | `GET /api/marks/student/{id}` | 200 list | empty message |
| Register student | `POST /api/students` | 201, go to detail | 400 invalid, 409 duplicate email |
| Edit student | `PUT /api/students/{id}` | 200, go to detail | 400, 404, 409 |
| Delete student | `DELETE /api/students/{id}` | 204, back to list | error message |
| Course list | `GET /api/courses` | 200 list | error panel + Retry |
| Course detail | `GET /api/courses/{id}` | 200 | 404 not-found page |

The API layer converts backend field names (`studentId`,
`studentName`, `courseId`, `courseName`) to the frontend names
(`id`, `name`, `title`) in one place, so components never see
backend naming. Local state changes only after a request
succeeds, using the record the backend returned - the list
always shows what is actually stored. Requests time out after
8 seconds (`AbortController`), and failures become an
`ApiError` with the HTTP status and the backend's message.

## Configuration

`student-react-app/.env.example` documents the one setting:

```
VITE_API_BASE_URL=http://localhost:8080/api
```

That default is used when no `.env` file exists. Copy
`.env.example` to `.env` only if your gateway runs elsewhere,
and restart the dev server after changing it - Vite reads env
values at startup.

## Backend setup needed first

Two small additions to the Day 12 backend, both in
[`backend-cors/`](backend-cors/README.md):

1. **CORS** - the backend has no CORS configuration, so the
   browser would block calls from `http://localhost:5173`.
   Add the `globalcors` block to the gateway (recommended) or
   the `CorsConfig` class to each service.
2. **Student update endpoint** - Day 12 supports create, read
   and delete but has no update, so the Edit page needs
   `PUT /students/{id}`. The controller and service methods
   are in `backend-cors/update-student-endpoint.md`.

## Run order

Backend first, then frontend:

1. In the Day 12 folder: `docker compose up -d` (MySQL and
   Kafka), add the CORS and update-endpoint changes above.
2. Start eureka-server, then student-service, course-service
   and marks-service, then api-gateway. Confirm all services
   are UP at http://localhost:8761.
3. Check the gateway answers:
   `curl http://localhost:8080/api/students`
4. Frontend:

   ```bash
   cd Day-21-React-Backend-Integration/student-react-app
   npm install
   npm run dev
   ```

5. Open http://localhost:5173, log in with any name and
   email, and open Students - the seeded students load from
   the database. Register a student: it appears in the list,
   and `curl http://localhost:8080/api/marks/events/received`
   shows the Kafka event the registration published. Edit and
   delete work from the detail page. Stop the gateway and
   reload Students to see the error panel, then restart it
   and use Retry.

## Evaluation checklist

- [x] React connected to the Spring Boot APIs through the
      gateway, base URL configurable by environment
- [x] Create, read, update and delete from the frontend
- [x] Search/filter over the loaded students
- [x] Loading, error (with Retry), empty and not-found states
- [x] Student Management mini-project frontend complete:
      auth, protected routes, nested/dynamic routing, forms
      with validation, live backend data

## Explanation points

- **Why an API layer:** pages ask for `fetchStudents()` and
  get data or an `ApiError`. URLs, headers, timeouts, error
  parsing and field-name conversion live in `src/api/`, so a
  backend change touches one folder, not every page.
- **Why the gateway:** one address for the frontend, routing
  and load balancing behind it, and CORS configured in one
  place instead of in every service.
- **CORS:** browsers block cross-origin reads unless the
  server allows the origin. `localhost:5173` to
  `localhost:8080` is cross-origin (different port), which is
  why the gateway needs the `globalcors` block. Tools like
  curl and Postman do not enforce CORS, so an API can work
  there and still fail in the browser.
- **State after success:** create/update/delete update local
  state only after the API confirms, with the returned
  record. The alternative, optimistic updates, feels faster
  but must roll back on failure.
- **Loading/error/empty are separate states:** loading means
  "not known yet", error means "known to have failed" and
  offers Retry, empty means "loaded fine, nothing there".
  Mixing them up is how blank pages happen.
- **Client search vs server search:** filtering the loaded
  list is instant and fine at this size. With thousands of
  records the search would move to a query parameter, for
  example `GET /api/students?department=CSE`, with paging.

Output cards are in [screenshots/](screenshots/README.md).
