# Day 29 - Angular Routing and REST API Integration

Building on Day 28: turn the single page into a routed
application and load real data from the Spring Boot backend
through the API gateway.

## What I built

- Routes in `src/app/app.routes.ts`: Home `/`, Students
  `/students`, Courses `/courses`, About `/about`, Login
  `/login`, and a `**` wildcard Page not found. Navigation uses
  `routerLink` with `routerLinkActive` highlighting, and pages
  render into `<router-outlet />`.
- An `Auth` service with demo login (any name/email, kept in
  `localStorage`) and an `authGuard` (`CanActivateFn`) protecting
  `/students`: guests are redirected to `/login` with a
  `returnUrl`, and land back on Students after signing in.
- `StudentApi` service using `HttpClient`
  (`provideHttpClient(withFetch())` in `app.config.ts`) calling
  the gateway at `http://localhost:8080/api` (configured in
  `src/environments/environment.ts`):
  `GET/POST/PUT/DELETE /students` and `GET /courses`. Backend
  field names (`studentId`, `studentName`) are mapped to the
  frontend model (`id`, `name`) in this one place.
- Students page with loading, error-with-Retry and empty states,
  client-side search, create/edit form and delete - local state
  only changes after the API call succeeds, and backend error
  messages (400 validation, 409 duplicate email) are shown.
- Courses page with the same loading/error handling.
- Unit tests for `StudentApi` with `HttpTestingController`:
  GET mapping, POST body field names and DELETE URL.

## Run it with the backend

1. In the Day 12 folder, add the gateway CORS configuration and
   the student update (PUT) endpoint from the Day 21
   `backend-cors/` snippets - the browser blocks cross-origin
   calls from `http://localhost:4200` without CORS.
2. Start the backend: `docker compose up -d`, then Eureka,
   student/course/marks services and the API gateway. Check
   `curl http://localhost:8080/api/students` returns students.
3. Start the frontend:

```bash
cd student-angular-app
npm install
ng serve            # http://localhost:4200
ng build
ng test --watch=false
```

Try: open Students as a guest (redirected to Login), sign in,
search `pri`, create Kavya Iyer / CSE / kavya@example.com / 85,
repeat the same email to see the 409 message, edit her marks,
delete her, then stop the gateway and reload to see the error
panel and Retry.

## Output

- `ng build` - initial bundle 364.69 kB, bundle generation complete.
- `ng test --watch=false` - 9 tests passed, including the
  `StudentApi` HTTP tests.
- `ng serve` - `/`, `/students`, `/courses`, `/about`, `/login`
  and unknown paths all serve the application shell (200); the
  router renders the matching page, including Page not found.
- The `/api/students` and `/api/courses` paths were also checked
  against a local server on port 8080 (200 responses, 404 for a
  missing student). Live CRUD against the full Spring Boot stack
  needs the backend running as described above.

Output cards are in [screenshots/](screenshots/README.md).

## Explanation points

- Routing maps URLs to components without page reloads;
  `routerLinkActive` styles the link for the current route, and
  the `**` wildcard catches unknown URLs.
- A route guard (`CanActivateFn`) decides whether navigation is
  allowed and can redirect instead - here to Login with a
  `returnUrl` so the user continues where they were headed.
- `HttpClient` returns RxJS observables; subscribing starts the
  request, and the `next`/`error` callbacks drive the loading,
  success and error states.
- Keeping the base URL in the environment file and the field
  mapping in the API service means backend changes touch one
  file, not every component.
- Demo login only guards the UI. Real security must be enforced
  by the backend, which is where Spring Security and JWT belong.
